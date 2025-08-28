package com.emergency.controller;

import com.emergency.model.Responder;
import com.emergency.model.Emergency;
import com.emergency.repository.ResponderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/responders")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class ResponderController {
    
    private final ResponderRepository responderRepository;
    
    @PostMapping
    public ResponseEntity<Responder> createResponder(@RequestBody Responder responder) {
        try {
            Responder savedResponder = responderRepository.save(responder);
            log.info("Created new responder: {}", savedResponder.getUnitNumber());
            return ResponseEntity.ok(savedResponder);
        } catch (Exception e) {
            log.error("Error creating responder: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping
    public ResponseEntity<List<Responder>> getAllResponders() {
        List<Responder> responders = responderRepository.findAll();
        return ResponseEntity.ok(responders);
    }
    
    @GetMapping("/available")
    public ResponseEntity<List<Responder>> getAvailableResponders() {
        List<Responder> availableResponders = responderRepository.findAvailableResponders();
        return ResponseEntity.ok(availableResponders);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Responder> getResponderById(@PathVariable Long id) {
        return responderRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PutMapping("/{id}/location")
    public ResponseEntity<String> updateResponderLocation(
            @PathVariable Long id,
            @RequestParam double latitude,
            @RequestParam double longitude) {
        
        try {
            Responder responder = responderRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Responder not found"));
            
            responder.updateLocation(latitude, longitude);
            responderRepository.save(responder);
            
            log.info("Updated location for responder {}: ({}, {})", 
                    responder.getUnitNumber(), latitude, longitude);
            
            return ResponseEntity.ok("Location updated successfully");
        } catch (Exception e) {
            log.error("Error updating responder location: {}", e.getMessage());
            return ResponseEntity.badRequest().body("Failed to update location: " + e.getMessage());
        }
    }
    
    @PutMapping("/{id}/status")
    public ResponseEntity<String> updateResponderStatus(
            @PathVariable Long id,
            @RequestParam Responder.ResponderStatus status) {
        
        try {
            Responder responder = responderRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Responder not found"));
            
            responder.setStatus(status);
            responder.setAvailable(status == Responder.ResponderStatus.AVAILABLE);
            responderRepository.save(responder);
            
            log.info("Updated status for responder {}: {}", responder.getUnitNumber(), status);
            
            return ResponseEntity.ok("Status updated successfully");
        } catch (Exception e) {
            log.error("Error updating responder status: {}", e.getMessage());
            return ResponseEntity.badRequest().body("Failed to update status: " + e.getMessage());
        }
    }
    
    @GetMapping("/type/{type}")
    public ResponseEntity<List<Responder>> getRespondersByType(@PathVariable Responder.ResponderType type) {
        List<Responder> responders = responderRepository.findByType(type);
        return ResponseEntity.ok(responders);
    }
    
    @GetMapping("/capability/{emergencyType}")
    public ResponseEntity<List<Responder>> getRespondersByCapability(@PathVariable Emergency.EmergencyType emergencyType) {
        List<Responder> responders = responderRepository.findByCapability(emergencyType);
        return ResponseEntity.ok(responders);
    }
    
    @GetMapping("/stats")
    public ResponseEntity<ResponderStats> getResponderStats() {
        long totalResponders = responderRepository.count();
        long availableResponders = responderRepository.countAvailableResponders();
        long activeResponders = responderRepository.findActiveResponders().size();
        
        ResponderStats stats = new ResponderStats(totalResponders, availableResponders, activeResponders);
        return ResponseEntity.ok(stats);
    }
    
    public static class ResponderStats {
        private final long totalResponders;
        private final long availableResponders;
        private final long activeResponders;
        
        public ResponderStats(long totalResponders, long availableResponders, long activeResponders) {
            this.totalResponders = totalResponders;
            this.availableResponders = availableResponders;
            this.activeResponders = activeResponders;
        }
        
        // Getters
        public long getTotalResponders() { return totalResponders; }
        public long getAvailableResponders() { return availableResponders; }
        public long getActiveResponders() { return activeResponders; }
    }
}
