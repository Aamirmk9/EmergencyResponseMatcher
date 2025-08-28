package com.emergency.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.Set;

@Entity
@Table(name = "responders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Responder {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    private String unitNumber;
    
    @Enumerated(EnumType.STRING)
    private ResponderType type;
    
    @Embedded
    private Location currentLocation;
    
    @Enumerated(EnumType.STRING)
    private ResponderStatus status;
    
    @ElementCollection
    @Enumerated(EnumType.STRING)
    private Set<Emergency.EmergencyType> capabilities;
    
    private boolean available;
    private LocalDateTime lastUpdated;
    
    @OneToMany(mappedBy = "assignedResponder")
    private Set<Emergency> assignedEmergencies;
    
    public enum ResponderType {
        AMBULANCE("Ambulance", "Medical emergencies, patient transport"),
        FIRE_TRUCK("Fire Truck", "Fire suppression, rescue operations"),
        POLICE_CAR("Police Car", "Law enforcement, traffic control"),
        RESCUE_VEHICLE("Rescue Vehicle", "Technical rescue, extraction"),
        HELICOPTER("Medical Helicopter", "Air medical transport, remote access");
        
        private final String displayName;
        private final String description;
        
        ResponderType(String displayName, String description) {
            this.displayName = displayName;
            this.description = description;
        }
        
        public String getDisplayName() {
            return displayName;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    public enum ResponderStatus {
        AVAILABLE("Available"),
        EN_ROUTE("En Route to Emergency"),
        ON_SCENE("On Scene"),
        RETURNING("Returning to Base"),
        MAINTENANCE("Under Maintenance"),
        OFF_DUTY("Off Duty");
        
        private final String displayName;
        
        ResponderStatus(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        lastUpdated = LocalDateTime.now();
    }
    
    public boolean canHandleEmergency(Emergency.EmergencyType emergencyType) {
        return capabilities.contains(emergencyType);
    }
    
    public boolean isAvailableForDispatch() {
        return available && status == ResponderStatus.AVAILABLE;
    }
    
    public void updateLocation(double latitude, double longitude) {
        this.currentLocation = new Location(latitude, longitude);
        this.lastUpdated = LocalDateTime.now();
    }
}
