@echo off
echo Fixing Gradle build issue...
echo.

echo Step 1: Stopping Gradle daemon...
call gradlew --stop

echo.
echo Step 2: Cleaning build...
call gradlew clean

echo.
echo Step 3: Building project...
call gradlew build

echo.
echo Done! If successful, you can now run the app.
pause
