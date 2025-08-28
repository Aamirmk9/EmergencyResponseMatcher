package com.emergency.repository;

import com.emergency.model.Responder;
import com.emergency.model.Emergency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface ResponderRepository extends JpaRepository<Responder, Long> {
    
    List<Responder> findByAvailableTrue();
    
    List<Responder> findByStatus(Responder.ResponderStatus status);
    
    List<Responder> findByType(Responder.ResponderType type);
    
    List<Responder> findByAvailableTrueAndStatus(Responder.ResponderStatus status);
    
    @Query("SELECT r FROM Responder r WHERE r.available = true AND r.status = 'AVAILABLE'")
    List<Responder> findAvailableResponders();
    
    @Query("SELECT r FROM Responder r WHERE :emergencyType MEMBER OF r.capabilities")
    List<Responder> findByCapability(@Param("emergencyType") Emergency.EmergencyType emergencyType);
    
    @Query("SELECT r FROM Responder r WHERE r.available = true AND :emergencyType MEMBER OF r.capabilities")
    List<Responder> findAvailableRespondersByCapability(@Param("emergencyType") Emergency.EmergencyType emergencyType);
    
    @Query("SELECT COUNT(r) FROM Responder r WHERE r.status = :status")
    long countByStatus(@Param("status") Responder.ResponderStatus status);
    
    @Query("SELECT COUNT(r) FROM Responder r WHERE r.available = true")
    long countAvailableResponders();
    
    @Query("SELECT r FROM Responder r WHERE r.status != 'OFF_DUTY' AND r.status != 'MAINTENANCE'")
    List<Responder> findActiveResponders();
}
