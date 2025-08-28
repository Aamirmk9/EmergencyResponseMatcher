package com.emergency.service;

import com.emergency.model.*;
import com.emergency.repository.EmergencyRepository;
import com.emergency.repository.ResponderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmergencyDispatchService {
    
    private final EmergencyRepository emergencyRepository;
    private final ResponderRepository responderRepository;
    private final GoogleMapsService googleMapsService;
    
    // Priority queue for emergency calls
    private final PriorityBlockingQueue<Emergency> emergencyQueue = new PriorityBlockingQueue<>(
            100, 
            Comparator.comparing(Emergency::getPriority, Comparator.comparingInt(Priority::getLevel))
    );
    
    // Track active dispatches
    private final Map<Long, DispatchTask> activeDispatches = new ConcurrentHashMap<>();
    
    @Async
    public CompletableFuture<DispatchResult> dispatchResponder(Emergency emergency) {
        log.info("Dispatching responder for emergency: {} (Priority: {})", 
                emergency.getId(), emergency.getPriority());
        
        try {
            // Find available responders
            List<Responder> availableResponders = findAvailableResponders(emergency);
            
            if (availableResponders.isEmpty()) {
                log.warn("No available responders for emergency: {}", emergency.getId());
                return CompletableFuture.completedFuture(
                        new DispatchResult(false, "No available responders", null, null)
                );
            }
            
            // Calculate routes and find best responder
            Responder bestResponder = findBestResponder(emergency, availableResponders);
            
            if (bestResponder == null) {
                return CompletableFuture.completedFuture(
                        new DispatchResult(false, "No suitable responder found", null, null)
                );
            }
            
            // Assign responder to emergency
            emergency.setAssignedResponder(bestResponder);
            emergency.setStatus(Emergency.EmergencyStatus.ASSIGNED);
            emergency.setRespondedAt(LocalDateTime.now());
            
            // Update responder status
            bestResponder.setStatus(Responder.ResponderStatus.EN_ROUTE);
            bestResponder.setAvailable(false);
            
            // Save changes
            emergencyRepository.save(emergency);
            responderRepository.save(bestResponder);
            
            // Create dispatch task for tracking
            DispatchTask dispatchTask = new DispatchTask(emergency, bestResponder);
            activeDispatches.put(emergency.getId(), dispatchTask);
            
            log.info("Successfully dispatched {} to emergency: {}", 
                    bestResponder.getUnitNumber(), emergency.getId());
            
            return CompletableFuture.completedFuture(
                    new DispatchResult(true, "Responder dispatched successfully", 
                            bestResponder, dispatchTask)
            );
            
        } catch (Exception e) {
            log.error("Error dispatching responder for emergency: {}", emergency.getId(), e);
            return CompletableFuture.completedFuture(
                    new DispatchResult(false, "Dispatch failed: " + e.getMessage(), null, null)
            );
        }
    }
    
    private List<Responder> findAvailableResponders(Emergency emergency) {
        return responderRepository.findByAvailableTrueAndStatus(Responder.ResponderStatus.AVAILABLE)
                .stream()
                .filter(responder -> responder.canHandleEmergency(emergency.getType()))
                .collect(Collectors.toList());
    }
    
    private Responder findBestResponder(Emergency emergency, List<Responder> availableResponders) {
        if (availableResponders.isEmpty()) {
            return null;
        }
        
        // Calculate routes for all responders
        List<CompletableFuture<ResponderRoute>> routeFutures = availableResponders.stream()
                .map(responder -> calculateRouteAsync(emergency, responder))
                .collect(Collectors.toList());
        
        // Wait for all route calculations to complete
        CompletableFuture.allOf(routeFutures.toArray(new CompletableFuture[0])).join();
        
        // Find responder with best route considering priority
        return routeFutures.stream()
                .map(CompletableFuture::join)
                .min(Comparator
                        .<ResponderRoute>comparing(route -> route.getRouteInfo().getDurationWithTrafficMinutes())
                        .thenComparing(route -> route.getResponder().getType().ordinal()))
                .map(ResponderRoute::getResponder)
                .orElse(null);
    }
    
    private CompletableFuture<ResponderRoute> calculateRouteAsync(Emergency emergency, Responder responder) {
        return googleMapsService.getRouteAsync(responder.getCurrentLocation(), emergency.getLocation())
                .thenApply(routeInfo -> new ResponderRoute(responder, routeInfo));
    }
    
    public void updateEmergencyStatus(Long emergencyId, Emergency.EmergencyStatus newStatus) {
        Emergency emergency = emergencyRepository.findById(emergencyId)
                .orElseThrow(() -> new RuntimeException("Emergency not found: " + emergencyId));
        
        emergency.setStatus(newStatus);
        
        switch (newStatus) {
            case ON_SCENE:
                emergency.getAssignedResponder().setStatus(Responder.ResponderStatus.ON_SCENE);
                break;
            case RESOLVED:
                emergency.setResolvedAt(LocalDateTime.now());
                emergency.getAssignedResponder().setStatus(Responder.ResponderStatus.AVAILABLE);
                emergency.getAssignedResponder().setAvailable(true);
                activeDispatches.remove(emergencyId);
                break;
        }
        
        emergencyRepository.save(emergency);
        responderRepository.save(emergency.getAssignedResponder());
        
        log.info("Updated emergency {} status to: {}", emergencyId, newStatus);
    }
    
    public List<DispatchTask> getActiveDispatches() {
        return new ArrayList<>(activeDispatches.values());
    }
    
    public void addToQueue(Emergency emergency) {
        emergencyQueue.offer(emergency);
        log.info("Added emergency {} to dispatch queue", emergency.getId());
    }
    
    public Emergency getNextEmergency() {
        try {
            return emergencyQueue.take();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
    }
    
    // Inner classes for dispatch tracking
    public static class DispatchResult {
        private final boolean success;
        private final String message;
        private final Responder assignedResponder;
        private final DispatchTask dispatchTask;
        
        public DispatchResult(boolean success, String message, Responder assignedResponder, DispatchTask dispatchTask) {
            this.success = success;
            this.message = message;
            this.assignedResponder = assignedResponder;
            this.dispatchTask = dispatchTask;
        }
        
        // Getters
        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public Responder getAssignedResponder() { return assignedResponder; }
        public DispatchTask getDispatchTask() { return dispatchTask; }
    }
    
    public static class ResponderRoute {
        private final Responder responder;
        private final GoogleMapsService.RouteInfo routeInfo;
        
        public ResponderRoute(Responder responder, GoogleMapsService.RouteInfo routeInfo) {
            this.responder = responder;
            this.routeInfo = routeInfo;
        }
        
        public Responder getResponder() { return responder; }
        public GoogleMapsService.RouteInfo getRouteInfo() { return routeInfo; }
    }
    
    public static class DispatchTask {
        private final Emergency emergency;
        private final Responder responder;
        private final LocalDateTime dispatchedAt;
        private final GoogleMapsService.RouteInfo routeInfo;
        
        public DispatchTask(Emergency emergency, Responder responder) {
            this.emergency = emergency;
            this.responder = responder;
            this.dispatchedAt = LocalDateTime.now();
            this.routeInfo = null; // Will be populated when route is calculated
        }
        
        // Getters
        public Emergency getEmergency() { return emergency; }
        public Responder getResponder() { return responder; }
        public LocalDateTime getDispatchedAt() { return dispatchedAt; }
        public GoogleMapsService.RouteInfo getRouteInfo() { return routeInfo; }
    }
}
