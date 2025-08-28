package com.emergency.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "emergencies")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Emergency {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Enumerated(EnumType.STRING)
    private EmergencyType type;
    
    @Enumerated(EnumType.STRING)
    private Priority priority;
    
    @Embedded
    private Location location;
    
    private String description;
    private String callerName;
    private String callerPhone;
    
    @Enumerated(EnumType.STRING)
    private EmergencyStatus status;
    
    private LocalDateTime reportedAt;
    private LocalDateTime respondedAt;
    private LocalDateTime resolvedAt;
    
    @ManyToOne
    @JoinColumn(name = "assigned_responder_id")
    private Responder assignedResponder;
    
    public enum EmergencyType {
        MEDICAL("Medical Emergency"),
        FIRE("Fire Emergency"),
        TRAFFIC_ACCIDENT("Traffic Accident"),
        NATURAL_DISASTER("Natural Disaster"),
        OTHER("Other");
        
        private final String displayName;
        
        EmergencyType(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    public enum Priority {
        CRITICAL(1, "Critical - Immediate response required"),
        HIGH(2, "High - Response within 10 minutes"),
        MEDIUM(3, "Medium - Response within 30 minutes"),
        LOW(4, "Low - Response within 1 hour");
        
        private final int level;
        private final String description;
        
        Priority(int level, String description) {
            this.level = level;
            this.description = description;
        }
        
        public int getLevel() {
            return level;
        }
        
        public String getDescription() {
            return description;
        }
        
        public boolean isHigherThan(Priority other) {
            return this.level < other.level;
        }
    }
    
    public enum EmergencyStatus {
        REPORTED("Reported"),
        ASSIGNED("Assigned to Responder"),
        EN_ROUTE("Responder En Route"),
        ON_SCENE("Responder On Scene"),
        RESOLVED("Resolved");
        
        private final String displayName;
        
        EmergencyStatus(String displayName) {
            this.displayName = displayName;
        }
        
        public String getDisplayName() {
            return displayName;
        }
    }
    
    @PrePersist
    protected void onCreate() {
        reportedAt = LocalDateTime.now();
        status = EmergencyStatus.REPORTED;
    }
}
