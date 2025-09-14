# Bike Rental Application

A comprehensive, production-ready bike rental web application built with Spring Boot and Thymeleaf.

## Features

### Core Features
- **User Registration & Verification**: Document-based verification system with driving license, age proof, and address proof
- **Authentication & Security**: JWT + session-based authentication, BCrypt password hashing, rate limiting
- **Bike Management**: CRUD operations for bikes with real-time availability checking
- **Booking System**: Hourly, daily, monthly, and subscription-based rentals
- **Payment Integration**: Stripe sandbox integration with webhooks
- **Real-time Tracking**: WebSocket-based location tracking during rides
- **Admin Dashboard**: User management, bike management, analytics, and reporting
- **Document Management**: File upload, approval workflow, and verification tracking

### Advanced Features
- **Peer-to-Peer Rentals**: Users can list their own bikes for rent
- **Fleet Management**: Bulk operations for delivery companies
- **Maintenance Tracking**: Service scheduling and maintenance logs
- **Rewards System**: Loyalty points, referral bonuses, and discount coupons
- **Disputes & Support**: Issue tracking and resolution system
- **Notifications**: Email and in-app notifications
- **Analytics**: Revenue tracking, utilization reports, and performance metrics

## Technology Stack

### Backend
- **Java 17** with **Spring Boot 3.2**
- **Spring Security** for authentication and authorization
- **Spring Data JPA** with **Hibernate** for database operations
- **MySQL 8.0** for data persistence
- **Flyway** for database migrations
- **JWT** for API authentication
- **WebSocket/STOMP** for real-time communication

### Frontend
- **Thymeleaf** templates for server-side rendering
- **HTML5, CSS3, JavaScript** (vanilla) for client-side functionality
- **Bootstrap** for responsive design
- **Leaflet/OpenStreetMap** for mapping functionality

### Infrastructure
- **Maven** for build management
- **JUnit 5 & Mockito** for testing
- **Spring Boot Actuator** for monitoring
- **Eclipse IDE** support for development

### External Services
- **Stripe** for payment processing (sandbox mode)
- **SMTP** for email notifications

## Quick Start

### Prerequisites
- Java 17+ installed
- Maven 3.6+ installed
- MySQL 8.0+ installed and running
- Eclipse IDE (recommended) or any IDE with Maven support

### Quick Start with Maven

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd bike-rental-app
   ```

2. **Setup MySQL database**
   ```sql
   # Connect to MySQL
   mysql -u root -p
   
   # Create database (application will auto-create if needed)
   CREATE DATABASE bike_rental;
   ```

3. **Run the application**
   ```bash
   # Option 1: Using Maven with default settings
   mvn spring-boot:run
   
   # Option 2: With custom database settings
   mvn spring-boot:run -Dspring-boot.run.jvmArguments="-DDB_USERNAME=youruser -DDB_PASSWORD=yourpass"
   
   # Option 3: Build and run JAR
   mvn clean package
   java -jar target/bike-rental-app-1.0.0.jar
   
   # Option 4: Use provided scripts
   ./run.sh    # Linux/Mac
   run.bat     # Windows
   ```

4. **Access the application**
   - Main Application: http://localhost:8080
   - Health Check: http://localhost:8080/actuator/health

### Eclipse IDE Setup

1. **Import Project**
   - File → Import → Existing Maven Projects
   - Browse to project folder and select it
   - Click Finish

2. **Run Configuration**
   - Right-click project → Run As → Maven build...
   - Goals: `spring-boot:run`
   - Click Run

3. **Alternative: Run Main Class**
   - Navigate to `BikeRentalApplication.java`
   - Right-click → Run As → Java Application

4. **Database Configuration**
   - Default MySQL connection: localhost:3306
   - Database: bike_rental
   - Username: root / Password: password
   - Application auto-creates database if it doesn't exist

See [eclipse-run-instructions.md](eclipse-run-instructions.md) for detailed setup guide.

## Configuration

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `DB_HOST` | Database host | localhost |
| `DB_PORT` | Database port | 3306 |
| `DB_NAME` | Database name | bike_rental |
| `DB_USERNAME` | Database username | root |
| `DB_PASSWORD` | Database password | password |
| `JWT_SECRET` | JWT signing secret | (required) |
| `JWT_EXPIRATION` | JWT expiration time (ms) | 86400000 |
| `UPLOAD_DIR` | File upload directory | ./uploads |
| `STRIPE_SECRET_KEY` | Stripe secret key | (required for payments) |
| `STRIPE_WEBHOOK_SECRET` | Stripe webhook secret | (required for webhooks) |
| `MAIL_HOST` | SMTP host | smtp.gmail.com |
| `MAIL_USERNAME` | SMTP username | (required for emails) |
| `MAIL_PASSWORD` | SMTP password | (required for emails) |

### Application Profiles

- **default**: Local development
- **docker**: Docker container deployment
- **prod**: Production deployment

## API Documentation

### Authentication Endpoints

- `POST /api/auth/register` - User registration
- `POST /api/auth/login` - User login
- `POST /api/auth/refresh` - Refresh JWT token
- `POST /api/auth/logout` - User logout
- `POST /api/auth/forgot-password` - Password reset request
- `POST /api/auth/reset-password` - Password reset

### Bike Management

- `GET /api/bikes` - List bikes with filters
- `GET /api/bikes/{id}` - Get bike details
- `POST /api/bikes` - Create bike (admin/fleet)
- `PUT /api/bikes/{id}` - Update bike (admin/fleet)
- `DELETE /api/bikes/{id}` - Delete bike (admin)

### Booking Management

- `GET /api/bookings` - List user bookings
- `POST /api/bookings` - Create booking
- `GET /api/bookings/{id}` - Get booking details
- `PUT /api/bookings/{id}/extend` - Extend booking
- `POST /api/bookings/{id}/cancel` - Cancel booking
- `POST /api/bookings/{id}/start` - Start rental
- `POST /api/bookings/{id}/end` - End rental

### Payment Processing

- `POST /api/payments/create-intent` - Create payment intent
- `POST /api/payments/webhook` - Stripe webhook handler

### Admin Endpoints

- `GET /api/admin/users` - List users
- `POST /api/admin/verify-user/{userId}` - Verify user
- `GET /api/admin/analytics` - Get analytics data

## Default Users

The application comes with pre-configured test users:

| Email | Password | Role | Status |
|-------|----------|------|---------|
| admin@bikerental.com | password | ADMIN | Verified |
| fleet@bikerental.com | password | FLEET | Verified |
| support@bikerental.com | password | SUPPORT | Verified |
| user@example.com | password | USER | Verified |
| jane@example.com | password | USER | Verified |
| unverified@example.com | password | USER | Unverified |

## Database Schema

The application uses the following main entities:

- **Users**: User accounts and authentication
- **Documents**: Verification documents (license, proofs)
- **Bikes**: Bike inventory and specifications
- **Bookings**: Rental bookings and lifecycle
- **Payments**: Payment transactions and processing
- **Telemetry**: Real-time location and speed data
- **Notifications**: User notifications and alerts
- **Disputes**: Issue tracking and resolution
- **Rewards**: Loyalty program and incentives
- **Maintenance Logs**: Service and repair tracking
- **Pricing Rules**: Dynamic pricing and promotions

## Testing

### Running Tests

```bash
# Run all tests
mvn test

# Run with coverage
mvn test jacoco:report

# Run integration tests only
mvn test -Dtest="**/*IT"
```

### Test Coverage

The application includes:
- Unit tests for service layer logic
- Integration tests for API endpoints
- Security tests for authentication
- Database tests with TestContainers

## Deployment

### Production Deployment

1. **Set up environment variables**
2. **Configure production database**
3. **Set up SSL certificates**
4. **Deploy with Docker Compose**

```bash
# Production deployment
docker-compose -f docker-compose.prod.yml up -d
```

### Monitoring

- Health checks: `/actuator/health`
- Metrics: `/actuator/metrics`
- Application logs: `/app/logs/bike-rental.log`

## Security

### Security Features

- **Authentication**: JWT + session-based authentication
- **Authorization**: Role-based access control (RBAC)
- **Password Security**: BCrypt hashing, complexity requirements
- **Rate Limiting**: Protection against brute force attacks
- **Account Security**: Account locking, failed attempt tracking
- **Data Protection**: Input validation, SQL injection prevention
- **File Upload Security**: Type and size validation
- **CSRF Protection**: Cross-site request forgery protection

### Security Best Practices

- Never commit secrets to version control
- Use environment variables for configuration
- Regularly update dependencies
- Monitor for security vulnerabilities
- Implement proper logging and monitoring

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Ensure all tests pass
6. Submit a pull request

## Troubleshooting

### Common Issues

1. **Database Constraint Conflict Error**
   If you see "Duplicate check constraint name 'chk_amounts'":
   ```bash
   # Reset the database and restart
   mysql -u root -p < reset-database.sql
   mvn clean spring-boot:run
   
   # Or use the fix script
   fix-and-restart.bat
   ```

2. **Database Connection Error**
   - Verify MySQL is running
   - Check username/password in environment variables
   - Ensure database `bike_rental` exists

3. **Port 8080 Already in Use**
   ```bash
   # Change port in application.yml or use environment variable
   export SERVER_PORT=8081
   ```

4. **Maven Build Issues**
   - Ensure Java 17+ is installed
   - Clear Maven cache: `mvn clean`

## Support

For issues and questions:
- Check the documentation
- Review existing issues
- Create a new issue with detailed information

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Roadmap

### Upcoming Features
- Mobile app integration
- Advanced analytics dashboard
- Machine learning for demand prediction
- Multi-language support
- Advanced fraud detection
- Integration with IoT devices
- Electric bike charging network integration

### Technical Improvements
- Microservices architecture migration
- Kubernetes deployment
- Advanced caching strategies
- Real-time analytics pipeline
- Automated testing pipeline
- Performance optimization
