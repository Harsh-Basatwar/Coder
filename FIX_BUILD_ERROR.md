# Fix: google-services.json Missing Error

## ✅ The file EXISTS and is in the correct location!

The `google-services.json` file is already in `app/google-services.json` with valid content.

The error is caused by **Gradle cache** not detecting the file after it was renamed.

---

## 🔧 Solution: Clear Gradle Cache

### Option 1: Using Android Studio (RECOMMENDED)
1. **Close Android Studio completely**
2. **Reopen Android Studio**
3. Click **File → Invalidate Caches → Invalidate and Restart**
4. Wait for indexing to complete
5. Click **Build → Clean Project**
6. Click **Build → Rebuild Project**

### Option 2: Using Command Line
```bash
# In Android Studio Terminal or Command Prompt:
cd C:\Users\harsh\AndroidStudioProjects\Coder

# Stop Gradle daemon
gradlew --stop

# Clean build
gradlew clean

# Rebuild
gradlew build
```

### Option 3: Run the Fix Script
Double-click `fix_build.bat` in the project root directory.

### Option 4: Manual Cache Clear
1. Close Android Studio
2. Delete these folders:
   - `C:\Users\harsh\AndroidStudioProjects\Coder\.gradle`
   - `C:\Users\harsh\AndroidStudioProjects\Coder\app\build`
   - `C:\Users\harsh\AndroidStudioProjects\Coder\build`
3. Reopen Android Studio
4. Let Gradle sync
5. Build → Rebuild Project

---

## 🎯 Quick Fix (Fastest)

**In Android Studio:**
1. **File → Sync Project with Gradle Files**
2. **Build → Clean Project**
3. **Build → Rebuild Project**

---

## ✅ Verification

After applying the fix, verify:
```bash
# Check file exists
dir app\google-services.json

# Should show: google-services.json (1,317 bytes)
```

---

## 🔍 Why This Happened

1. File was renamed from `google-services (7).json` to `google-services.json`
2. Gradle cached the old state (file missing)
3. Gradle didn't detect the renamed file
4. Solution: Clear cache and resync

---

## 📝 File Location Confirmed

✅ **Correct location**: `C:\Users\harsh\AndroidStudioProjects\Coder\app\google-services.json`  
✅ **File size**: 1,317 bytes  
✅ **Content**: Valid Firebase configuration  
✅ **Package name**: com.mit.codingPractice ✓  

---

## 🚀 After Fix

Once the build succeeds:
1. Run the app
2. Test Firebase features
3. Check `QUICK_START.md` for next steps

---

## ❌ If Still Not Working

Try this nuclear option:
1. Close Android Studio
2. Copy `google-services.json` to desktop (backup)
3. Delete entire `.gradle` folder in project
4. Delete `app\build` folder
5. Reopen Android Studio
6. Wait for Gradle sync
7. Build → Rebuild Project

---

## 📞 Need Help?

The file is definitely there and valid. This is purely a Gradle cache issue.

**Most reliable fix**: File → Invalidate Caches → Invalidate and Restart
