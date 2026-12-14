@echo off
echo ==========================================
echo       Restaurant System Debug Mode
echo ==========================================
echo.
echo [1] Checking directory...
dir "mysql-connector-j-9.5.0\mysql-connector-j-9.5.0.jar"
if %errorlevel% neq 0 (
    echo [ERROR] Driver file NOT found! check the folder name.
    pause
    exit /b
)
echo [OK] Driver found.
echo.
echo [2] Compiling...
javac RestaurantSystem/*.java
if %errorlevel% neq 0 (
    echo [ERROR] Compilation failed.
    pause
    exit /b
)
echo [OK] Compilation successful.
echo.
echo [3] Running Application...
echo Command: java -cp ".;mysql-connector-j-9.5.0/mysql-connector-j-9.5.0.jar" RestaurantSystem.RestaurantSystem
java -cp ".;mysql-connector-j-9.5.0/mysql-connector-j-9.5.0.jar" RestaurantSystem.RestaurantSystem
echo.
echo [INFO] Application closed.
pause
