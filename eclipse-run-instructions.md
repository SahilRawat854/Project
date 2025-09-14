# Running Bike Rental Application in Eclipse

## Prerequisites
- Eclipse IDE with Spring Tools Suite (STS) plugin
- Java 17+ installed
- Maven integration in Eclipse
- MySQL 8.0+ installed and running

## Setup Steps

### 1. Import Project
1. Open Eclipse
2. File → Import → Existing Maven Projects
3. Browse to the project folder containing `pom.xml`
4. Click Finish

### 2. Configure Run Configuration
1. Right-click on project → Run As → Maven build...
2. In Goals field, enter: `spring-boot:run`
3. Click Run

### 3. Alternative - Run Main Class
1. Navigate to `src/main/java/com/bikerental/BikeRentalApplication.java`
2. Right-click → Run As → Java Application

### 4. Setup MySQL Database
```sql
# Connect to MySQL
mysql -u root -p

# Create database
CREATE DATABASE bike_rental;

# Create user (optional)
CREATE USER 'bikeuser'@'localhost' IDENTIFIED BY 'bikepass';
GRANT ALL PRIVILEGES ON bike_rental.* TO 'bikeuser'@'localhost';
FLUSH PRIVILEGES;
```

### 5. Access Application
- **Web Application**: http://localhost:8080
- **API Endpoints**: http://localhost:8080/api/*
- **MySQL Database**: localhost:3306/bike_rental

### 5. Test Accounts
- **Admin**: admin@bikerental.com / admin123
- **User**: user@bikerental.com / user123
- **New User**: newuser@bikerental.com / newuser123

### 6. Troubleshooting

**If compilation errors occur:**
1. Right-click project → Maven → Reload Projects
2. Project → Clean → Select project → Clean

**If MySQL connection fails:**
- Ensure MySQL service is running
- Verify database credentials in application.yml
- Check if database 'bike_rental' exists

**If port 8080 is busy:**
- Add JVM argument: `-Dserver.port=8081`
- Or modify `application.yml`

### 7. Development Tips
- **Live Reload**: Application supports hot reloading of Thymeleaf templates
- **Database**: MySQL persists data between restarts
- **Logs**: Check Eclipse console for application logs
- **Debug**: Set breakpoints and use Eclipse debugger
- **Database Management**: Use MySQL Workbench or phpMyAdmin for database management

### 8. Building JAR
1. Right-click project → Run As → Maven build...
2. Goals: `clean package`
3. JAR will be created in `target/` folder
4. Run with: `java -jar target/bike-rental-app-1.0.0.jar`
