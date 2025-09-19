# Pave TV Dashboard - Android TV App

An Android TV application built with Kotlin and Jetpack Compose for managing orders and organizations on large screen devices.

## Prerequisites

Before you begin, make sure you have:

- **Android Studio** (latest version recommended)
- **USB cable** OR your Android TV and computer on the same Wi-Fi network
- **google-services.json** file (provided with the project)

## How to Import Project into Android Studio

1. **Open Android Studio**
2. **Click "Open"** on the welcome screen
3. **Navigate to the project folder**: `/Users/vedantreddymuskawar/Pave TV App`
4. **Select the root folder** and click "Open"
5. **Wait for sync to complete** - Android Studio will automatically detect this as a Gradle project and sync dependencies

## How to Add google-services.json

The `google-services.json` file is already included in the project at:
```
app/google-services.json
```

This file contains Firebase configuration and is already properly placed. **No additional setup needed** for this file.

## How to Run on Android TV Emulator

1. **Open Android Studio**
2. **Go to Tools → AVD Manager**
3. **Click "Create Virtual Device"**
4. **Select "TV" category**
5. **Choose a device** (e.g., "Android TV (1080p)")
6. **Download and select a system image** (API 26 or higher recommended)
7. **Finish setup** and click the play button next to your emulator
8. **In Android Studio**, click the green "Run" button (▶️)
9. **Select your Android TV emulator** from the device list
10. **Wait for the app to install and launch**

## How to Run on a Real Android TV

### Step 1: Enable Developer Options on Your TV

1. **On your Android TV**: Go to **Settings → About**
2. **Click on "Build number" 7 times** until you see "You are now a developer!"
3. **Go back to Settings → Device Preferences → Developer options**
4. **Enable "ADB debugging"**

### Step 2: Find Your TV's IP Address

1. **On your Android TV**: Go to **Settings → Network & Internet**
2. **Select your Wi-Fi network**
3. **Note down the IP address** (e.g., 192.168.1.100)

### Step 3: Connect and Install from Your Computer

1. **Open Terminal/Command Prompt** on your computer
2. **Connect to your TV**:
   ```bash
   adb connect 192.168.1.100
   ```
   (Replace with your TV's actual IP address)
3. **Build the app** (if not already built):
   ```bash
   cd "/Users/vedantreddymuskawar/Pave TV App"
   ./gradlew assembleDebug
   ```
4. **Install the app**:
   ```bash
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```
5. **Launch the app** on your TV from the app drawer

## How to Use the App

### 1. Login Screen
- **Enter your phone number** (10 digits for India)
- **Click "Send OTP"** to receive verification code
- **Enter the 6-digit OTP** and click "Verify"
- **OR** use the "Debug: Sign in as test user" button for testing

### 2. Organization Selection
- **Select your organization** from the list of available organizations
- **Use D-pad navigation** to move between organization cards
- **Press OK/Select** to choose an organization

### 3. Dashboard
- **View Today's Summary** on the left panel:
  - Total Orders
  - Total Quantity  
  - Total Value
- **Browse Recent Orders** on the right panel
- **Use D-pad navigation** to move between cards
- **Press OK/Select** on an order card to view full details
- **Press Back** to sign out

## Troubleshooting Tips

### Firebase Authentication Issues

**Problem**: App shows "Authentication failed" or can't sign in
**Solutions**:
1. **Check internet connection** - Firebase requires internet access
2. **Verify phone number format** - Use 10 digits for India (+91)
3. **Use debug sign-in** - Click "Debug: Sign in as test user" for testing
4. **Check Firebase console** - Ensure your project has Phone Authentication enabled

### Missing google-services.json

**Problem**: Build fails with "google-services.json not found"
**Solutions**:
1. **Verify file location**: Check that `app/google-services.json` exists
2. **Check file permissions**: Ensure the file is readable
3. **Re-download from Firebase**: If missing, download from Firebase Console

### Firestore Database Errors

**Problem**: App shows "Error loading organizations" or similar database errors
**Solutions**:
1. **Create Firestore Index**: The app requires a composite index for the MEMBERSHIP collection
   - Go to: https://console.firebase.google.com/v1/r/project/apex-21cd0/firestore/indexes
   - Click "Create Index" for the provided URL
   - Or manually create an index with:
     - Collection: `MEMBERSHIP`
     - Fields: `isActive` (Ascending), `userID` (Ascending), `createdAt` (Descending)

2. **Check Firestore Rules**: Ensure your Firestore security rules allow reading from MEMBERSHIP collection
3. **Verify internet connection**: Firestore requires internet access

### ADB Connection Issues

**Problem**: Can't connect to Android TV via ADB
**Solutions**:
1. **Check IP address**: Ensure you're using the correct IP address
2. **Same network**: Verify both devices are on the same Wi-Fi network
3. **Firewall settings**: Check if your firewall is blocking ADB connections
4. **Try USB connection**: Use a USB cable instead of wireless ADB

### App Performance Issues

**Problem**: App is slow or crashes
**Solutions**:
1. **Restart the app**: Close and reopen the application
2. **Clear app data**: Go to Settings → Apps → Pave TV Dashboard → Storage → Clear Data
3. **Check TV storage**: Ensure sufficient storage space on the TV
4. **Update TV software**: Keep your Android TV updated

### D-pad Navigation Issues

**Problem**: Remote control navigation not working properly
**Solutions**:
1. **Check remote batteries**: Replace remote control batteries
2. **Restart the app**: Close and reopen the application
3. **Use keyboard**: Connect a USB keyboard for testing
4. **Check TV settings**: Ensure TV remote is properly paired

## Getting Help

If you encounter issues not covered here:

1. **Check the logs**: Use `adb logcat` to see detailed error messages
2. **Contact support**: Reach out to your development team
3. **Check Firebase Console**: Verify your Firebase project settings
4. **Test on emulator first**: Try running on Android TV emulator before real device

## Project Information

- **Package Name**: `com.pave.tvdashboard`
- **Target SDK**: 34
- **Minimum SDK**: 26
- **Firebase Project**: `apex-21cd0`
- **Built with**: Kotlin, Jetpack Compose, Material3

---

**Note**: This app is optimized for Android TV devices with remote control navigation. For the best experience, use an Android TV remote or compatible D-pad navigation device.