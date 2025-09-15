@echo off
echo Fixing MySQL setup for Bike Rental Application...

echo.
echo Step 1: Setting up MySQL root password and creating database...
echo Please enter your MySQL root password when prompted.

mysql -u root -p -e "ALTER USER 'root'@'localhost' IDENTIFIED BY 'root'; CREATE DATABASE IF NOT EXISTS bike_rental CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci; FLUSH PRIVILEGES;"

echo.
echo Step 2: Creating dedicated user for the application...
mysql -u root -proot -e "CREATE USER IF NOT EXISTS 'bikeuser'@'localhost' IDENTIFIED BY 'bikepass'; GRANT ALL PRIVILEGES ON bike_rental.* TO 'bikeuser'@'localhost'; FLUSH PRIVILEGES;"

echo.
echo Step 3: Testing connection with root user...
mysql -u root -proot -e "SHOW DATABASES;"

echo.
echo Step 4: Testing connection with bikeuser...
mysql -u bikeuser -pbikepass -e "USE bike_rental; SHOW TABLES;"

echo.
echo MySQL setup complete!
echo You can now use either:
echo - root/root (for development)
echo - bikeuser/bikepass (for production)
pause
