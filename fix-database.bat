@echo off
echo Fixing database connection issues...

echo.
echo Step 1: Creating database and user...
mysql -u root -p -e "DROP DATABASE IF EXISTS bike_rental; CREATE DATABASE bike_rental CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci; CREATE USER IF NOT EXISTS 'bikeuser'@'localhost' IDENTIFIED BY 'bikepass'; GRANT ALL PRIVILEGES ON bike_rental.* TO 'bikeuser'@'localhost'; FLUSH PRIVILEGES;"

echo.
echo Step 2: Testing connection with bikeuser...
mysql -u bikeuser -pbikepass -e "USE bike_rental; SHOW TABLES;"

echo.
echo Step 3: If connection fails, trying alternative approach...
mysql -u root -p -e "ALTER USER 'bikeuser'@'localhost' IDENTIFIED BY 'bikepass'; FLUSH PRIVILEGES;"

echo.
echo Database setup complete!
pause
