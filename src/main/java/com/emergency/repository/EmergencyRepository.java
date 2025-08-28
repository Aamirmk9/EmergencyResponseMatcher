package com.emergency.repository;

import com.emergency.model.Emergency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EmergencyRepository extends JpaRepository<Emergency, Long> {
    
    List<Emergency> findByStatus(Emergency.EmergencyStatus status);
    
    List<Emergency> findByPriority(Emergency.Priority priority);
    
    List<Emergency> findByType(Emergency.EmergencyType type);
    
    List<Emergency> findByAssignedResponderId(Long responderId);
    
    @Query("SELECT e FROM Emergency e WHERE e.reportedAt BETWEEN :startTime AND :endTime")
    List<Emergency> findByTimeRange(@Param("startTime") LocalDateTime startTime, 
                                   @Param("endTime") LocalDateTime endTime);
    
    @Query("SELECT e FROM Emergency e WHERE e.status = 'RESOLVED' AND e.resolvedAt IS NOT NULL")
    List<Emergency> findResolvedEmergencies();
    
    @Query("SELECT e FROM Emergency e WHERE e.status != 'RESOLVED' ORDER BY e.priority, e.reportedAt")
    List<Emergency> findActiveEmergencies();
    
    @Query("SELECT COUNT(e) FROM Emergency e WHERE e.status = :status")
    long countByStatus(@Param("status") Emergency.EmergencyStatus status);
    
    @Query("SELECT AVG(TIMESTAMPDIFF(MINUTE, e.reportedAt, e.respondedAt)) FROM Emergency e " +
           "WHERE e.respondedAt IS NOT NULL")
    Double getAverageResponseTime();
}
