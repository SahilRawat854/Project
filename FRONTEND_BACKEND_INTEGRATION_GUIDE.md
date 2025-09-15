# SpinGo Frontend-Backend Integration Guide

This guide explains how to run the SpinGo bike rental application with separate frontend and backend components, and how to integrate them.

## 📁 Project Structure

```
Project/
├── frontend/                 # Frontend (HTML/CSS/JS)
│   ├── index.html           # Home page
│   ├── login.html           # Login page
│   ├── css/
│   │   └── style.css        # Custom styles
│   └── js/
│       ├── app.js           # Main application logic
│       └── auth.js          # Authentication logic
├── backend/                 # Backend (Spring Boot API)
│   ├── src/
│   │   └── main/
│   │       ├── java/        # Java source code
│   │       └── resources/   # Configuration files
│   ├── pom.xml              # Maven dependencies
│   └── setup-mysql.sql      # Database setup
└── FRONTEND_BACKEND_INTEGRATION_GUIDE.md
```

## 🚀 Quick Start

### Option 1: Run Both Separately (Recommended)

#### 1. Start the Backend API
```bash
# Navigate to backend directory
cd backend

# Start the Spring Boot application
mvn spring-boot:run
```
The backend will start on `http://localhost:8082`

#### 2. Start the Frontend
```bash
# Navigate to frontend directory
cd frontend

# Option A: Using Python (if installed)
python -m http.server 3000

# Option B: Using Node.js (if installed)
npx http-server -p 3000

# Option C: Using PHP (if installed)
php -S localhost:3000

# Option D: Simply open index.html in browser
# Double-click on frontend/index.html
```

The frontend will be available at `http://localhost:3000` (or file:// protocol if opened directly)

### Option 2: Run Backend Only (API Mode)

```bash
cd backend
mvn spring-boot:run
```

Access the API at: `http://localhost:8082/api/health`

## 🔧 Configuration

### Backend Configuration

The backend is configured in `backend/src/main/resources/application.yml`:

```yaml
server:
  port: 8082

# CORS Configuration for Frontend Integration
cors:
  allowed-origins: 
    - "http://localhost:3000"
    - "http://127.0.0.1:3000"
    - "file://"
  allowed-methods:
    - GET
    - POST
    - PUT
    - DELETE
    - OPTIONS
  allowed-headers:
    - "*"
  allow-credentials: true
```

### Frontend Configuration

The frontend API base URL is configured in `frontend/js/app.js`:

```javascript
class SpinGoApp {
    constructor() {
        this.apiBaseUrl = 'http://localhost:8082/api';
        // ...
    }
}
```

## 🔌 API Integration

### How Frontend Connects to Backend

1. **Health Check**: Frontend checks backend availability at `/api/health`
2. **Authentication**: Login requests go to `/api/auth/login`
3. **Data Fetching**: Bike data comes from `/api/bikes/popular`
4. **CORS**: Backend allows requests from frontend origins

### API Endpoints

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/health` | GET | Health check |
| `/api/auth/login` | POST | User authentication |
| `/api/bikes/popular` | GET | Get popular bikes |
| `/api/bikes` | GET | Get all bikes |
| `/api/users` | GET | Get user data |

### Frontend-Backend Communication

```javascript
// Example API call from frontend
async loadPopularBikes() {
    try {
        const response = await fetch(`${this.apiBaseUrl}/bikes/popular`);
        if (response.ok) {
            const bikes = await response.json();
            this.renderBikes(bikes, bikesContainer);
        }
    } catch (error) {
        console.log('API call failed, using mock data');
        this.renderMockBikes(bikesContainer);
    }
}
```

## 🎯 Features

### Frontend Features
- ✅ Responsive design with Bootstrap 5
- ✅ Real-time API connection status
- ✅ Mock data fallback when backend is offline
- ✅ Authentication with demo accounts
- ✅ Dynamic bike loading
- ✅ Error handling and user feedback

### Backend Features
- ✅ RESTful API endpoints
- ✅ CORS configuration for frontend
- ✅ Health check endpoint
- ✅ Authentication system
- ✅ Database integration
- ✅ Spring Boot auto-configuration

## 🔍 Testing

### Test Backend API
```bash
# Health check
curl http://localhost:8082/api/health

# Expected response:
{
  "status": "UP",
  "timestamp": "2024-01-01T12:00:00",
  "service": "SpinGo Bike Rental API",
  "version": "1.0.0"
}
```

### Test Frontend
1. Open `frontend/index.html` in browser
2. Check API status indicator (top-right corner)
3. Try logging in with demo accounts:
   - Admin: `admin@bikerental.com` / `password`
   - User: `user@example.com` / `password`
   - Fleet: `fleet@bikerental.com` / `password`

## 🛠️ Development

### Adding New API Endpoints

1. **Backend**: Add controller method in `backend/src/main/java/com/bikerental/controller/`
2. **Frontend**: Add API call in `frontend/js/app.js`

Example:
```java
// Backend Controller
@GetMapping("/api/bikes/{id}")
public ResponseEntity<Bike> getBike(@PathVariable Long id) {
    // Implementation
}
```

```javascript
// Frontend API call
async getBikeDetails(bikeId) {
    const response = await fetch(`${this.apiBaseUrl}/bikes/${bikeId}`);
    return response.json();
}
```

### Adding New Frontend Pages

1. Create HTML file in `frontend/` directory
2. Include CSS and JS files
3. Update navigation in `index.html`
4. Add routing logic in `app.js`

## 🐛 Troubleshooting

### Common Issues

#### Backend Won't Start
- Check if port 8082 is available
- Verify MySQL is running
- Check database credentials in `application.yml`

#### Frontend Can't Connect to Backend
- Verify backend is running on port 8082
- Check CORS configuration
- Look for console errors in browser

#### CORS Errors
- Ensure `CorsConfig.java` is properly configured
- Check `allowed-origins` in `application.yml`
- Verify frontend URL matches allowed origins

### Debug Mode

#### Backend Debug
```bash
cd backend
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Ddebug=true"
```

#### Frontend Debug
Open browser developer tools (F12) and check:
- Console for JavaScript errors
- Network tab for API call status
- Application tab for stored data

## 📱 Demo Accounts

| Role | Email | Password | Access |
|------|-------|----------|--------|
| Admin | admin@bikerental.com | password | Full system access |
| User | user@example.com | password | Standard user features |
| Fleet | fleet@bikerental.com | password | Fleet management |

## 🔄 Deployment

### Backend Deployment
```bash
cd backend
mvn clean package
java -jar target/bike-rental-app-1.0.0.jar
```

### Frontend Deployment
- Upload `frontend/` directory to web server
- Update `apiBaseUrl` in `app.js` to production API URL
- Configure CORS for production domain

## 📞 Support

For issues or questions:
1. Check the console logs (both browser and backend)
2. Verify all services are running
3. Check network connectivity
4. Review this integration guide

---

**Happy Coding! 🚴‍♂️**
