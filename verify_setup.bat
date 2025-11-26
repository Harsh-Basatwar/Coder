@echo off
echo ========================================
echo Verifying Coder Project Setup
echo ========================================
echo.

echo Checking google-services.json...
if exist "app\google-services.json" (
    echo [OK] google-services.json found in app\ directory
    dir app\google-services.json | find "google-services.json"
) else (
    echo [ERROR] google-services.json NOT FOUND!
    echo Please download from Firebase Console
)

echo.
echo Checking AndroidManifest.xml...
if exist "app\src\main\AndroidManifest.xml" (
    echo [OK] AndroidManifest.xml found
) else (
    echo [ERROR] AndroidManifest.xml NOT FOUND!
)

echo.
echo Checking network_security_config.xml...
if exist "app\src\main\res\xml\network_security_config.xml" (
    echo [OK] network_security_config.xml found
) else (
    echo [ERROR] network_security_config.xml NOT FOUND!
)

echo.
echo Checking build.gradle...
if exist "app\build.gradle" (
    echo [OK] app\build.gradle found
) else (
    echo [ERROR] app\build.gradle NOT FOUND!
)

echo.
echo ========================================
echo Verification Complete
echo ========================================
echo.
echo If all files show [OK], the issue is Gradle cache.
echo.
echo SOLUTION: In Android Studio:
echo 1. File -^> Invalidate Caches -^> Invalidate and Restart
echo 2. Build -^> Clean Project
echo 3. Build -^> Rebuild Project
echo.
pause
