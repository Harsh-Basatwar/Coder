# Quick Start Guide

Get your Coder app running in 5 minutes! ⚡

## ✅ Prerequisites Check
- [ ] Android Studio installed
- [ ] Firebase account created
- [ ] Internet connection active

## 🚀 5-Minute Setup

### Step 1: Firebase (2 minutes)
1. Go to [Firebase Console](https://console.firebase.com)
2. Create new project → Name it "Coder"
3. Add Android app → Package: `com.mit.codingPractice`
4. Download `google-services.json` → Place in `app/` folder
5. Enable Authentication → Email/Password ✅
6. Create Firestore Database → Production mode ✅

### Step 2: Gemini AI (1 minute)
1. Go to [Google AI Studio](https://makersuite.google.com/app/apikey)
2. Create API Key → Copy it
3. Open `ProblemActivity.java` (line 337)
4. Replace API key:
   ```java
   String apiKey = "YOUR_KEY_HERE";
   ```

### Step 3: Build & Run (2 minutes)
```bash
# Open terminal in project directory
./gradlew clean
./gradlew build

# Run on device/emulator
./gradlew installDebug
```

## 🎉 You're Done!

### First Launch
1. App opens → Click "Sign Up"
2. Create account (any email/password)
3. Dashboard loads with 15 problems
4. Click any problem → Start coding!

## 🧪 Quick Test

### Test AI Hints
1. Open "Two Sum" problem
2. Click "💡 Get Hint"
3. Should show AI-generated hint ✅

### Test Code Execution
1. Paste this code:
   ```java
   public class Main {
       public static void main(String[] args) {
           System.out.println("Hello, Coder!");
       }
   }
   ```
2. Click "Run Code"
3. Should show: "Output: Hello, Coder!" ✅

## ❌ Issues?

### AI Hints Not Working?
```bash
# Check logs
adb logcat | grep AIHint
```
- Verify API key is correct
- Check internet connection

### Firebase Not Connecting?
- Verify `google-services.json` exists in `app/` folder
- Check file is named exactly `google-services.json` (not `google-services (7).json`)

### Build Errors?
```bash
# Clean and rebuild
./gradlew clean
./gradlew build
```

## 📚 Need More Help?

- **Detailed Setup**: See `SETUP_GUIDE.md`
- **Troubleshooting**: See `TROUBLESHOOTING.md`
- **All Fixes**: See `FIXES_APPLIED.md`

## 🎯 What's Working

✅ User Authentication  
✅ Google Sign-In  
✅ 15 Sample Problems  
✅ Code Editor (Java & C++)  
✅ Code Execution  
✅ AI Hints (Gemini)  
✅ Test Cases  
✅ Progress Tracking  

## 🔥 Pro Tips

1. **Filter Problems**: Use Easy/Medium/Hard buttons
2. **Switch Language**: Click "Java" button to toggle C++
3. **Quick Print**: Type `sout` in Java editor (auto-expands)
4. **View Progress**: Menu → Progress
5. **Get Hints**: Click 💡 button anytime

## 📱 Recommended Test Device

- **Emulator**: Pixel 5, API 33
- **Physical**: Android 7.0+ (API 24+)

## ⚡ Quick Commands

```bash
# View logs
adb logcat | grep "CodingPractice"

# Clear app data
adb shell pm clear com.mit.codingPractice

# Reinstall
./gradlew uninstallAll && ./gradlew installDebug
```

---

**Ready to code?** Open the app and start solving problems! 🚀
