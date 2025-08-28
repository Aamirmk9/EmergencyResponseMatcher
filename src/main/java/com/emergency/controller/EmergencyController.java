package com.emergency.controller;

import com.emergency.model.Emergency;
import com.emergency.model.Responder;
import com.emergency.service.EmergencyDispatchService;
import com.emergency.service.EmergencyDispatchService.DispatchResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/emergencies")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class EmergencyController {
    
    private final EmergencyDispatchService dispatchService;
    
    @PostMapping("/report")
    public CompletableFuture<ResponseEntity<DispatchResult>> reportEmergency(@RequestBody Emergency emergency) {
        log.info("Received emergency report: {}", emergency.getDescription());
        
        return dispatchService.dispatchResponder(emergency)
                .thenApply(result -> {
                    if (result.isSuccess()) {
                        return ResponseEntity.ok(result);
                    } else {
                        return ResponseEntity.badRequest().body(result);
                    }
                });
    }
    
    @PostMapping("/{emergencyId}/dispatch")
    public CompletableFuture<ResponseEntity<DispatchResult>> dispatchToEmergency(@PathVariable Long emergencyId) {
        // This would typically get the emergency from a repository
        // For now, we'll create a mock emergency
        Emergency emergency = new Emergency();
        emergency.setId(emergencyId);
        
        return dispatchService.dispatchResponder(emergency)
                .thenApply(result -> ResponseEntity.ok(result));
    }
    
    @PutMapping("/{emergencyId}/status")
    public ResponseEntity<String> updateEmergencyStatus(
            @PathVariable Long emergencyId,
            @RequestParam Emergency.EmergencyStatus status) {
        
        try {
            dispatchService.updateEmergencyStatus(emergencyId, status);
            return ResponseEntity.ok("Emergency status updated successfully");
        } catch (Exception e) {
            log.error("Error updating emergency status: {}", e.getMessage());
            return ResponseEntity.badRequest().body("Failed to update status: " + e.getMessage());
        }
    }
    
    @GetMapping("/active")
    public ResponseEntity<List<EmergencyDispatchService.DispatchTask>> getActiveDispatches() {
        List<EmergencyDispatchService.DispatchTask> activeDispatches = dispatchService.getActiveDispatches();
        return ResponseEntity.ok(activeDispatches);
    }
    
    @GetMapping("/queue/next")
    public ResponseEntity<Emergency> getNextEmergency() {
        Emergency nextEmergency = dispatchService.getNextEmergency();
        if (nextEmergency != null) {
            return ResponseEntity.ok(nextEmergency);
        } else {
            return ResponseEntity.noContent().build();
        }
    }
}
