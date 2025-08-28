package com.emergency.service;

import com.emergency.model.*;
import com.emergency.repository.EmergencyRepository;
import com.emergency.repository.ResponderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class DataInitializationService implements CommandLineRunner {
    
    private final ResponderRepository responderRepository;
    private final EmergencyRepository emergencyRepository;
    
    @Override
    public void run(String... args) throws Exception {
        log.info("Initializing emergency responder system with sample data...");
        
        // Initialize responders if none exist
        if (responderRepository.count() == 0) {
            initializeResponders();
        }
        
        log.info("Data initialization completed. Total responders: {}", responderRepository.count());
    }
    
    private void initializeResponders() {
        // Create ambulance units
        createResponder("Ambulance-01", Responder.ResponderType.AMBULANCE, 
                new Location(40.7128, -74.0060), // New York City
                new HashSet<>(Arrays.asList(Emergency.EmergencyType.MEDICAL, Emergency.EmergencyType.TRAFFIC_ACCIDENT)));
        
        createResponder("Ambulance-02", Responder.ResponderType.AMBULANCE,
                new Location(40.7589, -73.9851), // Midtown Manhattan
                new HashSet<>(Arrays.asList(Emergency.EmergencyType.MEDICAL, Emergency.EmergencyType.TRAFFIC_ACCIDENT)));
        
        // Create fire trucks
        createResponder("FireTruck-01", Responder.ResponderType.FIRE_TRUCK,
                new Location(40.7505, -73.9934), // Chelsea
                new HashSet<>(Arrays.asList(Emergency.EmergencyType.FIRE, Emergency.EmergencyType.NATURAL_DISASTER, Emergency.EmergencyType.TRAFFIC_ACCIDENT)));
        
        createResponder("FireTruck-02", Responder.ResponderType.FIRE_TRUCK,
                new Location(40.7484, -73.9857), // Flatiron District
                new HashSet<>(Arrays.asList(Emergency.EmergencyType.FIRE, Emergency.EmergencyType.NATURAL_DISASTER, Emergency.EmergencyType.TRAFFIC_ACCIDENT)));
        
        // Create police cars
        createResponder("Police-01", Responder.ResponderType.POLICE_CAR,
                new Location(40.7589, -73.9851), // Midtown
                new HashSet<>(Arrays.asList(Emergency.EmergencyType.TRAFFIC_ACCIDENT, Emergency.EmergencyType.OTHER)));
        
        createResponder("Police-02", Responder.ResponderType.POLICE_CAR,
                new Location(40.7505, -73.9934), // Chelsea
                new HashSet<>(Arrays.asList(Emergency.EmergencyType.TRAFFIC_ACCIDENT, Emergency.EmergencyType.OTHER)));
        
        // Create rescue vehicle
        createResponder("Rescue-01", Responder.ResponderType.RESCUE_VEHICLE,
                new Location(40.7484, -73.9857), // Flatiron District
                new HashSet<>(Arrays.asList(Emergency.EmergencyType.TRAFFIC_ACCIDENT, Emergency.EmergencyType.NATURAL_DISASTER, Emergency.EmergencyType.OTHER)));
        
        // Create medical helicopter
        createResponder("MedEvac-01", Responder.ResponderType.HELICOPTER,
                new Location(40.6413, -73.7781), // JFK Airport area
                new HashSet<>(Arrays.asList(Emergency.EmergencyType.MEDICAL, Emergency.EmergencyType.TRAFFIC_ACCIDENT, Emergency.EmergencyType.NATURAL_DISASTER)));
        
        log.info("Created {} responders", responderRepository.count());
    }
    
    private void createResponder(String unitNumber, Responder.ResponderType type, 
                                Location location, Set<Emergency.EmergencyType> capabilities) {
        
        Responder responder = new Responder();
        responder.setName("Unit " + unitNumber);
        responder.setUnitNumber(unitNumber);
        responder.setType(type);
        responder.setCurrentLocation(location);
        responder.setStatus(Responder.ResponderStatus.AVAILABLE);
        responder.setCapabilities(capabilities);
        responder.setAvailable(true);
        
        responderRepository.save(responder);
        log.debug("Created responder: {}", unitNumber);
    }
    
    public void createSampleEmergency() {
        Emergency emergency = new Emergency();
        emergency.setType(Emergency.EmergencyType.MEDICAL);
        emergency.setPriority(Emergency.Priority.HIGH);
        emergency.setLocation(new Location(40.7589, -73.9851)); // Midtown Manhattan
        emergency.setDescription("Chest pain and difficulty breathing");
        emergency.setCallerName("John Doe");
        emergency.setCallerPhone("555-0123");
        
        emergencyRepository.save(emergency);
        log.info("Created sample emergency: {}", emergency.getId());
    }
}
