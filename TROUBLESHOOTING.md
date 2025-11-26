# Troubleshooting Guide

## Issues Fixed

### ✅ 1. Google Services Configuration
**Problem**: `google-services (7).json` had wrong filename
**Solution**: Renamed to `google-services.json`
**Status**: FIXED

### ✅ 2. AI Hint Integration
**Problem**: AI hints not working properly
**Solution**: 
- Added proper error handling with response code checking
- Added connection timeout (15 seconds)
- Added detailed logging with "AIHint" tag
- Created network security configuration
- Added UTF-8 encoding for API requests

**How to verify**:
1. Open any problem
2. Click "💡 Get Hint" button
3. Check Logcat for "AIHint" logs
4. Should receive AI-powered hints from Google Gemini

### ✅ 3. Sample Data Initialization
**Problem**: Sample problems loaded every app start
**Solution**: Added check to initialize only if collection is empty
**Status**: FIXED

### ✅ 4. Material Design 3
**Problem**: Missing Material Design 3 library
**Solution**: Added `com.google.android.material:material:1.11.0` dependency
**Status**: FIXED

## Common Issues & Solutions

### Issue: Google Sign-In Not Working
**Error**: "Developer error. Please add SHA-1 fingerprint"

**Solution**:
1. Get your SHA-1 fingerprint:
   ```bash
   cd android
   ./gradlew signingReport
   ```
2. Add SHA-1 to Firebase Console:
   - Go to Project Settings
   - Add fingerprint under "Your apps" section
3. Download new `google-services.json`
4. Replace old file and rebuild

### Issue: Firebase Connection Failed
**Error**: "Failed to load problems"

**Solution**:
1. Check internet connection
2. Verify Firebase project is active
3. Check Firestore rules:
   ```
   rules_version = '2';
   service cloud.firestore {
     match /databases/{database}/documents {
       match /problems/{problem} {
         allow read: if true;
         allow write: if request.auth != null;
       }
       match /submissions/{submission} {
         allow read, write: if request.auth != null;
       }
       match /users/{userId} {
         allow read, write: if request.auth != null && request.auth.uid == userId;
       }
     }
   }
   ```

### Issue: Code Execution Timeout
**Error**: "Error: timeout"

**Solution**:
- Check internet connection
- Piston API might be down (check https://emkc.org/api/v2/piston/runtimes)
- Code might have infinite loop

### Issue: AI Hints Return Error
**Error**: "Failed to get hint: API Error (403)"

**Solution**:
1. Check Gemini API key is valid
2. Enable Gemini API in Google Cloud Console
3. Check API quota limits
4. Verify network security config allows googleapis.com

**Check Logcat**:
```
adb logcat | grep AIHint
```

### Issue: App Crashes on Startup
**Possible Causes**:
1. Missing google-services.json
2. Firebase not initialized
3. Network security config error

**Solution**:
1. Verify `google-services.json` exists in `app/` directory
2. Check AndroidManifest has correct application name
3. Clean and rebuild project:
   ```bash
   ./gradlew clean
   ./gradlew build
   ```

### Issue: Problems Not Loading
**Solution**:
1. Check Firestore has problems collection
2. Restart app to trigger sample data initialization
3. Check Firestore rules allow read access
4. Verify internet connection

### Issue: Submissions Not Saving
**Solution**:
1. Ensure user is logged in
2. Check Firestore rules allow write for authenticated users
3. Verify Firebase Auth is working

## Debug Commands

### View Logcat for specific tags:
```bash
# AI Hints
adb logcat | grep AIHint

# Dashboard
adb logcat | grep DashboardActivity

# Problem Activity
adb logcat | grep ProblemActivity

# Firebase
adb logcat | grep Firebase
```

### Clear app data:
```bash
adb shell pm clear com.mit.codingPractice
```

### Reinstall app:
```bash
./gradlew uninstallAll
./gradlew installDebug
```

## Firebase Setup Checklist

- [ ] Firebase project created
- [ ] Android app added to Firebase
- [ ] `google-services.json` downloaded and placed in `app/` directory
- [ ] SHA-1 fingerprint added (for Google Sign-In)
- [ ] Email/Password authentication enabled
- [ ] Firestore database created
- [ ] Firestore rules configured
- [ ] Google Sign-In configured with OAuth client ID

## API Keys

### Gemini AI API Key
Location: `ProblemActivity.java` line 337
```java
String apiKey = "AIzaSyDnDfNfgmyYhyoLVve8iThB15yXgwI5MjU";
```

**Note**: This is a demo key. For production:
1. Get your own key from Google AI Studio
2. Store in BuildConfig or secure location
3. Never commit API keys to version control

### Piston API
- No API key required
- Free tier available
- Base URL: https://emkc.org/api/v2/piston/

## Performance Tips

1. **Enable ProGuard** for release builds
2. **Use ViewBinding** (already implemented)
3. **Implement pagination** for large problem lists
4. **Cache API responses** to reduce network calls
5. **Use WorkManager** for background tasks

## Security Recommendations

1. **Move API keys to BuildConfig**:
   ```gradle
   buildConfigField "String", "GEMINI_API_KEY", "\"your-key-here\""
   ```

2. **Implement Firestore Security Rules**:
   - Restrict write access to authenticated users
   - Validate data before writing
   - Use field-level security

3. **Enable App Check** for Firebase:
   - Protects backend from abuse
   - Verifies requests come from your app

4. **Obfuscate code** with ProGuard/R8

## Testing

### Unit Tests
```bash
./gradlew test
```

### Instrumented Tests
```bash
./gradlew connectedAndroidTest
```

### Manual Testing Checklist
- [ ] User registration works
- [ ] Email/password login works
- [ ] Google Sign-In works
- [ ] Problems load correctly
- [ ] Code execution works (Java)
- [ ] Code execution works (C++)
- [ ] Test cases run correctly
- [ ] AI hints work
- [ ] Submissions save to Firestore
- [ ] Progress tracking works
- [ ] Logout works

## Support

If issues persist:
1. Check Firebase Console for errors
2. Review Logcat output
3. Verify all dependencies are synced
4. Clean and rebuild project
5. Invalidate caches and restart Android Studio

## Version Info
- Min SDK: 24 (Android 7.0)
- Target SDK: 35 (Android 15)
- Compile SDK: 35
- Java Version: 11
