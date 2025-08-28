# Emergency Responder System - Demo Guide

## 🚀 Quick Demo

### 1. Start the System
```bash
# Windows
run.bat

# Or manually
mvn spring-boot:run
```

### 2. Access the Web Interface
Open your browser and go to: http://localhost:8080

### 3. Test Emergency Reporting
Use the web form to report an emergency, or use the API directly:

#### Report a Medical Emergency
```bash
curl -X POST http://localhost:8080/api/emergencies/report \
  -H "Content-Type: application/json" \
  -d '{
    "type": "MEDICAL",
    "priority": "HIGH",
    "location": {
      "latitude": 40.7589,
      "longitude": -73.9851
    },
    "description": "Chest pain and difficulty breathing",
    "callerName": "John Doe",
    "callerPhone": "555-0123"
  }'
```

#### Report a Fire Emergency
```bash
curl -X POST http://localhost:8080/api/emergencies/report \
  -H "Content-Type: application/json" \
  -d '{
    "type": "FIRE",
    "priority": "CRITICAL",
    "location": {
      "latitude": 40.7505,
      "longitude": -73.9934
    },
    "description": "Building fire on 3rd floor",
    "callerName": "Jane Smith",
    "callerPhone": "555-0456"
  }'
```

### 4. Check Active Dispatches
```bash
curl http://localhost:8080/api/emergencies/active
```

### 5. View Available Responders
```bash
curl http://localhost:8080/api/responders/available
```

### 6. Update Responder Location
```bash
curl -X PUT "http://localhost:8080/api/responders/1/location?latitude=40.7600&longitude=-73.9900"
```

### 7. Update Emergency Status
```bash
curl -X PUT "http://localhost:8080/api/emergencies/1/status?status=ON_SCENE"
```

## 🧪 Test Scenarios

### Scenario 1: High-Priority Medical Emergency
1. Report a medical emergency with HIGH priority
2. System automatically finds nearest available ambulance
3. Responder is dispatched and status updated
4. Monitor response progress

### Scenario 2: Critical Fire Emergency
1. Report a fire emergency with CRITICAL priority
2. System prioritizes fire truck dispatch
3. Multiple responders may be assigned if needed
4. Track response time and status

### Scenario 3: Multiple Concurrent Emergencies
1. Report several emergencies simultaneously
2. System handles priority queuing
3. Efficient responder allocation
4. Monitor dispatch performance

## 📊 Monitoring Dashboard

The web interface provides:
- Real-time emergency statistics
- Active dispatch tracking
- Responder availability status
- Response time metrics
- Interactive emergency map (placeholder)

## 🔧 API Testing with Postman

Import these sample requests into Postman:

### Environment Variables
```
baseUrl: http://localhost:8080
apiUrl: {{baseUrl}}/api
```

### Collection
1. **Report Emergency** - POST {{apiUrl}}/emergencies/report
2. **Get Active Dispatches** - GET {{apiUrl}}/emergencies/active
3. **Get Available Responders** - GET {{apiUrl}}/responders/available
4. **Update Responder Location** - PUT {{apiUrl}}/responders/{id}/location
5. **Update Emergency Status** - PUT {{apiUrl}}/emergencies/{id}/status

## 🎯 Expected Results

### Successful Emergency Report
```json
{
  "success": true,
  "message": "Responder dispatched successfully",
  "assignedResponder": {
    "id": 1,
    "unitNumber": "Ambulance-01",
    "type": "AMBULANCE",
    "status": "EN_ROUTE"
  }
}
```

### Active Dispatch List
```json
[
  {
    "emergency": {
      "id": 1,
      "type": "MEDICAL",
      "priority": "HIGH",
      "description": "Chest pain and difficulty breathing"
    },
    "responder": {
      "unitNumber": "Ambulance-01",
      "type": "AMBULANCE"
    },
    "dispatchedAt": "2024-01-15T10:30:00"
  }
]
```

## 🚨 Troubleshooting

### Common Issues
1. **Port already in use**: Change `server.port` in `application.properties`
2. **Database connection**: H2 console available at `/h2-console`
3. **Google Maps API**: System works without API key (uses fallback calculations)
4. **Java version**: Ensure Java 11+ is installed

### Logs
Check console output for:
- System startup messages
- Emergency dispatch logs
- Error messages and stack traces
- Performance metrics

## 🎉 Demo Success Criteria

✅ System starts without errors  
✅ Web interface loads at localhost:8080  
✅ Can report new emergencies  
✅ Responders are automatically assigned  
✅ Emergency status can be updated  
✅ Active dispatches are visible  
✅ API endpoints respond correctly  

## 🔮 Next Steps

After successful demo:
1. Configure Google Maps API for real routing
2. Add authentication and security
3. Implement persistent database
4. Add real-time notifications
5. Scale for production use
