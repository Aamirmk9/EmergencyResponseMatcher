# Emergency Responder Matching System

A comprehensive emergency dispatch system that simulates dispatching the nearest responders (ambulance, fire truck, police, etc.) to emergencies using Java backend with concurrency handling and Google Maps API integration.

## 🚨 Features

### Core Functionality
- **Nearest Responder Lookup**: Automatically finds and dispatches the closest available responder
- **Multi-Priority Handling**: Supports Critical, High, Medium, and Low priority emergency calls
- **Response Time Benchmarking**: Tracks and analyzes response times for performance optimization
- **Real-time Dispatch Tracking**: Monitor active dispatches and responder status in real-time

### Emergency Types Supported
- 🚑 Medical Emergencies
- 🔥 Fire Emergencies  
- 🚗 Traffic Accidents
- 🌪️ Natural Disasters
- ⚠️ Other Emergencies

### Responder Types
- 🚑 Ambulance Units
- 🚒 Fire Trucks
- 🚓 Police Cars
- 🚁 Medical Helicopters
- 🚐 Rescue Vehicles

## 🏗️ Architecture

### Tech Stack
- **Backend**: Java 11 + Spring Boot 2.7.0
- **Database**: H2 In-Memory Database (configurable for production)
- **API**: RESTful Web Services
- **Maps**: Google Maps API for routing and distance calculations
- **Frontend**: Modern responsive web interface with Bootstrap 5
- **Concurrency**: Async processing with CompletableFuture

### Key Components
- **EmergencyDispatchService**: Core dispatch logic with priority queuing
- **GoogleMapsService**: Route calculation and traffic-aware routing
- **DataInitializationService**: Sample data population for testing
- **REST Controllers**: API endpoints for emergency management
- **Repository Layer**: Data access with Spring Data JPA

## 🚀 Quick Start

### Prerequisites
- Java 11 or higher
- Maven 3.6+
- Google Maps API key (optional, system works with fallback calculations)

### Installation

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd emergency-responder
   ```

2. **Configure Google Maps API (Optional)**
   - Get a Google Maps API key from [Google Cloud Console](https://console.cloud.google.com/)
   - Edit `src/main/resources/application.properties`
   - Replace `YOUR_GOOGLE_MAPS_API_KEY_HERE` with your actual API key

3. **Build and run**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

4. **Access the system**
   - Web Interface: http://localhost:8080
   - API Base URL: http://localhost:8080/api
   - H2 Database Console: http://localhost:8080/h2-console

## 📱 Usage

### Web Interface
The system provides a modern, responsive web interface with:
- **Dashboard**: Real-time statistics and emergency map
- **Emergency Reporting**: Form to report new emergencies
- **Active Dispatches**: Live tracking of ongoing emergency responses
- **Responder Management**: Monitor and manage responder status

### API Endpoints

#### Emergency Management
- `POST /api/emergencies/report` - Report a new emergency
- `GET /api/emergencies/active` - Get active dispatches
- `PUT /api/emergencies/{id}/status` - Update emergency status

#### Responder Management
- `GET /api/responders` - List all responders
- `GET /api/responders/available` - Get available responders
- `PUT /api/responders/{id}/location` - Update responder location
- `PUT /api/responders/{id}/status` - Update responder status

### Sample Emergency Report
```json
{
  "type": "MEDICAL",
  "priority": "HIGH",
  "location": {
    "latitude": 40.7589,
    "longitude": -73.9851
  },
  "description": "Chest pain and difficulty breathing",
  "callerName": "John Doe",
  "callerPhone": "555-0123"
}
```

## 🔧 Configuration

### Application Properties
Key configuration options in `application.properties`:

```properties
# Server Configuration
server.port=8080

# Database Configuration
spring.datasource.url=jdbc:h2:mem:emergencydb
spring.h2.console.enabled=true

# Google Maps API
google.maps.api.key=YOUR_API_KEY_HERE

# Async Configuration
spring.task.execution.pool.core-size=5
spring.task.execution.pool.max-size=10
```

### Database Configuration
The system uses H2 in-memory database by default. For production, you can configure:
- MySQL/PostgreSQL for persistent storage
- Connection pooling
- Database clustering for high availability

## 📊 System Features

### Priority-Based Dispatch
- **Critical**: Immediate response required
- **High**: Response within 10 minutes
- **Medium**: Response within 30 minutes  
- **Low**: Response within 1 hour

### Intelligent Routing
- **Google Maps Integration**: Real-time traffic-aware routing
- **Fallback Calculations**: Haversine formula when API unavailable
- **Multi-modal Support**: Driving, walking, and emergency vehicle routing

### Concurrency Handling
- **Async Processing**: Non-blocking emergency dispatch
- **Priority Queues**: Thread-safe emergency prioritization
- **Resource Management**: Efficient responder allocation

### Performance Monitoring
- **Response Time Tracking**: Average response time calculations
- **Dispatch Analytics**: Success rates and efficiency metrics
- **Real-time Updates**: Live status monitoring

## 🧪 Testing

### Sample Data
The system automatically populates with sample responders:
- 2 Ambulance units
- 2 Fire trucks
- 2 Police cars
- 1 Rescue vehicle
- 1 Medical helicopter

### Test Scenarios
1. **Report Medical Emergency**: Test high-priority dispatch
2. **Update Responder Location**: Simulate GPS tracking
3. **Emergency Status Updates**: Track response progression
4. **Multiple Concurrent Calls**: Test system scalability

## 🔒 Security Considerations

- **API Rate Limiting**: Implement request throttling
- **Authentication**: Add JWT-based authentication
- **Authorization**: Role-based access control
- **Data Encryption**: Encrypt sensitive information
- **Audit Logging**: Track all system activities

## 🚀 Production Deployment

### Recommended Setup
1. **Database**: PostgreSQL with connection pooling
2. **Caching**: Redis for session and data caching
3. **Load Balancer**: Nginx for traffic distribution
4. **Monitoring**: Prometheus + Grafana for metrics
5. **Logging**: ELK stack for centralized logging

### Environment Variables
```bash
export GOOGLE_MAPS_API_KEY="your_api_key"
export DB_HOST="your_db_host"
export DB_PASSWORD="your_db_password"
export SERVER_PORT="8080"
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🆘 Support

For support and questions:
- Create an issue in the repository
- Contact the development team
- Check the documentation

## 🔮 Future Enhancements

- **Real-time GPS Integration**: Live responder tracking
- **Machine Learning**: Predictive dispatch optimization
- **Mobile Apps**: iOS/Android responder applications
- **Integration APIs**: Connect with existing emergency systems
- **Advanced Analytics**: Predictive maintenance and resource planning

---

**Note**: This is a simulation system designed for educational and testing purposes. For production emergency response systems, additional safety measures, redundancy, and compliance with local regulations are required.
