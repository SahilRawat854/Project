@echo off
echo ========================================
echo   BIKE RENTAL PROJECT VALIDATION
echo ========================================
echo.

echo [1/7] Checking project structure...
if exist "src\main\java\com\bikerental\BikeRentalApplication.java" (
    echo ✅ Main application class found
) else (
    echo ❌ Main application class missing
)

if exist "pom.xml" (
    echo ✅ Maven POM file found
) else (
    echo ❌ Maven POM file missing
)

echo.
echo [2/7] Checking configuration files...
if exist "src\main\resources\application.yml" (
    echo ✅ Application configuration found
) else (
    echo ❌ Application configuration missing
)

if exist "setup-mysql.sql" (
    echo ✅ Database setup script found
) else (
    echo ❌ Database setup script missing
)

echo.
echo [3/7] Checking entities...
if exist "src\main\java\com\bikerental\model\User.java" (
    echo ✅ User entity found
) else (
    echo ❌ User entity missing
)

if exist "src\main\java\com\bikerental\model\Bike.java" (
    echo ✅ Bike entity found
) else (
    echo ❌ Bike entity missing
)

if exist "src\main\java\com\bikerental\model\Booking.java" (
    echo ✅ Booking entity found
) else (
    echo ❌ Booking entity missing
)

echo.
echo [4/7] Checking repositories...
if exist "src\main\java\com\bikerental\repository\UserRepository.java" (
    echo ✅ UserRepository found
) else (
    echo ❌ UserRepository missing
)

if exist "src\main\java\com\bikerental\repository\BikeRepository.java" (
    echo ✅ BikeRepository found
) else (
    echo ❌ BikeRepository missing
)

if exist "src\main\java\com\bikerental\repository\BookingRepository.java" (
    echo ✅ BookingRepository found
) else (
    echo ❌ BookingRepository missing
)

if exist "src\main\java\com\bikerental\repository\DisputeRepository.java" (
    echo ✅ DisputeRepository found
) else (
    echo ❌ DisputeRepository missing
)

if exist "src\main\java\com\bikerental\repository\RewardRepository.java" (
    echo ✅ RewardRepository found
) else (
    echo ❌ RewardRepository missing
)

echo.
echo [5/7] Checking services...
if exist "src\main\java\com\bikerental\service\UserService.java" (
    echo ✅ UserService found
) else (
    echo ❌ UserService missing
)

if exist "src\main\java\com\bikerental\service\BookingService.java" (
    echo ✅ BookingService found
) else (
    echo ❌ BookingService missing
)

if exist "src\main\java\com\bikerental\service\PaymentService.java" (
    echo ✅ PaymentService found
) else (
    echo ❌ PaymentService missing
)

echo.
echo [6/7] Checking controllers...
if exist "src\main\java\com\bikerental\controller\AuthController.java" (
    echo ✅ AuthController found
) else (
    echo ❌ AuthController missing
)

if exist "src\main\java\com\bikerental\controller\BookingController.java" (
    echo ✅ BookingController found
) else (
    echo ❌ BookingController missing
)

if exist "src\main\java\com\bikerental\controller\AdminController.java" (
    echo ✅ AdminController found
) else (
    echo ❌ AdminController missing
)

echo.
echo [7/7] Checking database migrations...
if exist "src\main\resources\db\migration\V1__Create_users_table.sql" (
    echo ✅ User table migration found
) else (
    echo ❌ User table migration missing
)

if exist "src\main\resources\db\migration\V12__Insert_seed_data.sql" (
    echo ✅ Seed data migration found
) else (
    echo ❌ Seed data migration missing
)

echo.
echo ========================================
echo   VALIDATION COMPLETE
echo ========================================
echo.
echo 📋 Next Steps:
echo   1. Make sure MySQL is running
echo   2. Run: mysql -u root -p ^< setup-mysql.sql
echo   3. Import project into Eclipse as Maven project
echo   4. Run: Maven build with goal 'spring-boot:run'
echo   5. Access: http://localhost:8080
echo.
echo 🔑 Test Accounts:
echo   Admin: admin@bikerental.com / admin123
echo   User:  user@bikerental.com / user123
echo.
pause
