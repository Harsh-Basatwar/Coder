# Complete Setup Guide

## Prerequisites
- ✅ Android Studio Arctic Fox or later
- ✅ JDK 11 or higher
- ✅ Android SDK API 24+
- ✅ Firebase account
- ✅ Google Cloud account (for Gemini AI)

## Step 1: Firebase Setup

### 1.1 Create Firebase Project
1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Click "Add project"
3. Enter project name: "Coder" (or your choice)
4. Disable Google Analytics (optional)
5. Click "Create project"

### 1.2 Add Android App
1. Click "Add app" → Android icon
2. Enter package name: `com.mit.codingPractice`
3. Enter app nickname: "Coder"
4. Click "Register app"

### 1.3 Download google-services.json
1. Download `google-services.json`
2. Place it in `app/` directory
3. **IMPORTANT**: File must be named exactly `google-services.json`

### 1.4 Enable Authentication
1. Go to Authentication → Sign-in method
2. Enable "Email/Password"
3. Enable "Google" (for Google Sign-In)

### 1.5 Configure Google Sign-In
1. Get SHA-1 fingerprint:
   ```bash
   cd android
   keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android
   ```
2. Copy SHA-1 fingerprint
3. Go to Firebase Project Settings
4. Under "Your apps", click "Add fingerprint"
5. Paste SHA-1 and save
6. Download new `google-services.json`

### 1.6 Create Firestore Database
1. Go to Firestore Database
2. Click "Create database"
3. Start in **production mode**
4. Choose location (closest to users)
5. Click "Enable"

### 1.7 Configure Firestore Rules
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Problems - read by anyone, write by authenticated users
    match /problems/{problem} {
      allow read: if true;
      allow write: if request.auth != null;
    }
    
    // Submissions - read/write by owner only
    match /submissions/{submission} {
      allow read: if request.auth != null && 
                     resource.data.userId == request.auth.uid;
      allow create: if request.auth != null && 
                       request.resource.data.userId == request.auth.uid;
    }
    
    // Users - read/write by owner only
    match /users/{userId} {
      allow read, write: if request.auth != null && 
                            request.auth.uid == userId;
    }
  }
}
```

## Step 2: Google Gemini AI Setup

### 2.1 Get API Key
1. Go to [Google AI Studio](https://makersuite.google.com/app/apikey)
2. Click "Create API Key"
3. Select your Google Cloud project
4. Copy the API key

### 2.2 Update API Key in Code
1. Open `ProblemActivity.java`
2. Find line ~337:
   ```java
   String apiKey = "YOUR_API_KEY_HERE";
   ```
3. Replace with your actual API key

**Security Note**: For production, use BuildConfig:
```gradle
// In app/build.gradle
android {
    defaultConfig {
        buildConfigField "String", "GEMINI_API_KEY", "\"your-key-here\""
    }
}

// In ProblemActivity.java
String apiKey = BuildConfig.GEMINI_API_KEY;
```

## Step 3: Project Setup

### 3.1 Clone/Open Project
```bash
git clone <repository-url>
cd Coder
```

### 3.2 Verify File Structure
```
Coder/
├── app/
│   ├── google-services.json  ← Must exist!
│   ├── build.gradle
│   └── src/
├── build.gradle
└── settings.gradle
```

### 3.3 Sync Gradle
1. Open project in Android Studio
2. Wait for Gradle sync
3. If errors, click "Sync Now"

### 3.4 Update Dependencies (if needed)
```gradle
// Check app/build.gradle has:
implementation 'com.google.android.material:material:1.11.0'
implementation 'com.google.firebase:firebase-auth:22.3.1'
implementation 'com.google.firebase:firebase-firestore:24.10.1'
```

## Step 4: Build & Run

### 4.1 Clean Build
```bash
./gradlew clean
./gradlew build
```

### 4.2 Run on Emulator
1. Create AVD (Android Virtual Device)
   - API Level 24 or higher
   - Recommended: Pixel 5, API 33
2. Click "Run" (Shift+F10)

### 4.3 Run on Physical Device
1. Enable Developer Options on device
2. Enable USB Debugging
3. Connect device via USB
4. Click "Run"

## Step 5: Initial App Launch

### 5.1 First Launch
- App will automatically initialize 15 sample problems
- Check Logcat for: "15 problems initialized"
- Check Firestore Console to verify problems collection

### 5.2 Create Test Account
1. Click "Sign Up"
2. Enter:
   - Name: Test User
   - Email: test@example.com
   - Password: test123
3. Click "Sign Up"

### 5.3 Verify Features
- ✅ Dashboard loads with 15 problems
- ✅ Filter by difficulty works
- ✅ Open a problem
- ✅ Code editor works
- ✅ Run code works
- ✅ AI hint works
- ✅ Submit code works

## Step 6: Testing

### 6.1 Test Code Execution
1. Open "Two Sum" problem
2. Paste test code:
   ```java
   import java.util.Scanner;
   public class Main {
       public static void main(String[] args) {
           Scanner sc = new Scanner(System.in);
           String[] nums = sc.nextLine().split(" ");
           int target = sc.nextInt();
           
           for (int i = 0; i < nums.length; i++) {
               for (int j = i + 1; j < nums.length; j++) {
                   if (Integer.parseInt(nums[i]) + Integer.parseInt(nums[j]) == target) {
                       System.out.println(i + " " + j);
                       return;
                   }
               }
           }
       }
   }
   ```
3. Click "Run Code" - should show output
4. Click "Submit" - should pass test cases

### 6.2 Test AI Hints
1. Open any problem
2. Click "💡 Get Hint"
3. Should show AI-generated hint
4. Check Logcat for "AIHint" logs

### 6.3 Test Google Sign-In
1. Logout
2. Click "Sign in with Google"
3. Select Google account
4. Should login successfully

## Troubleshooting

### Build Errors
```bash
# Clear cache
./gradlew clean

# Invalidate caches in Android Studio
File → Invalidate Caches → Invalidate and Restart
```

### Firebase Connection Issues
- Verify `google-services.json` is correct
- Check internet connection
- Verify Firebase project is active

### Google Sign-In Fails
- Add SHA-1 fingerprint to Firebase
- Download new `google-services.json`
- Rebuild project

### AI Hints Not Working
- Verify Gemini API key is valid
- Check Logcat for error messages
- Ensure network security config is correct

## Production Deployment

### 1. Update API Keys
- Move to BuildConfig or secure storage
- Never commit keys to version control

### 2. Enable ProGuard
```gradle
buildTypes {
    release {
        minifyEnabled true
        proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
    }
}
```

### 3. Generate Signed APK
1. Build → Generate Signed Bundle/APK
2. Create new keystore (save securely!)
3. Build release APK

### 4. Update Firestore Rules
- Tighten security rules
- Add data validation
- Implement rate limiting

### 5. Enable Firebase App Check
- Protects backend from abuse
- Verifies requests from your app

## Next Steps

1. ✅ Test all features thoroughly
2. ✅ Add more problems to Firestore
3. ✅ Customize UI/theme
4. ✅ Add analytics (Firebase Analytics)
5. ✅ Implement push notifications
6. ✅ Add leaderboard feature
7. ✅ Implement code sharing

## Support Resources

- [Firebase Documentation](https://firebase.google.com/docs)
- [Android Developer Guide](https://developer.android.com)
- [Gemini API Docs](https://ai.google.dev/docs)
- [Piston API Docs](https://github.com/engineer-man/piston)

## Quick Reference

### Important Files
- `app/google-services.json` - Firebase config
- `app/src/main/AndroidManifest.xml` - App manifest
- `app/src/main/res/xml/network_security_config.xml` - Network config
- `ProblemActivity.java` - Main problem solving screen
- `CodingPracticeApplication.java` - App initialization

### Key Commands
```bash
# Build
./gradlew build

# Clean
./gradlew clean

# Install
./gradlew installDebug

# Uninstall
adb uninstall com.mit.codingPractice

# View logs
adb logcat | grep "CodingPractice"
```

## Checklist

Before deploying:
- [ ] All features tested
- [ ] API keys secured
- [ ] ProGuard enabled
- [ ] Firestore rules configured
- [ ] App signed with release key
- [ ] Privacy policy added
- [ ] Terms of service added
- [ ] App tested on multiple devices
- [ ] Performance optimized
- [ ] Security audit completed

---

**Need Help?** Check `TROUBLESHOOTING.md` for common issues and solutions.
