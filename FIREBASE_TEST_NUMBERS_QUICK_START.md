# Firebase Test Phone Numbers - Quick Start

## 🚀 Quick Setup (5 minutes)

### 1. Configure Test Numbers in Firebase Console
1. Go to: https://console.firebase.google.com/project/apex-21cd0/authentication/providers
2. Click **Phone** provider
3. Scroll to **"Test phone numbers"** section
4. Add these test numbers:

| Phone Number | Verification Code | Role |
|--------------|-------------------|------|
| +91 9999999999 | 123456 | Test User |

5. Click **Save**

### 2. Test the Authentication
1. **Run your app** on Android TV
2. **Enter test phone number**: `9999999999` (app automatically adds +91)
3. **Click "Send OTP"**
4. **Enter verification code**: `123456`
5. **Click "Verify"**

✅ **Success!** You're now authenticated with Firebase test phone numbers.

## 🎯 Benefits Over Debug Button

| Feature | Debug Button | Firebase Test Numbers |
|---------|-------------|----------------------|
| **Real Authentication Flow** | ❌ Mock | ✅ Real Firebase Auth |
| **User ID Format** | `test_user_debug` | `+919999999999` |
| **SMS Costs** | N/A | ✅ Free |
| **Production Testing** | ❌ Not suitable | ✅ Perfect |
| **Firestore Integration** | ❌ Requires mock data | ✅ Works with real data |

## 📱 Updated Login Screen

The login screen now shows:
- **Debug button** (current method)
- **Firebase test phone numbers** (recommended method)
- **Instructions** for using test numbers

## 🔧 Next Steps

1. **Create test data** in Firestore for the test phone numbers
2. **Use test numbers** instead of debug button
3. **Test organization selection** and dashboard
4. **Remove debug button** for production builds

## 🆘 Need Help?

- **Test numbers not working?** Check Firebase Console configuration
- **Still getting errors?** Check the main README.md troubleshooting section
- **Want to create test data?** See FIREBASE_TEST_PHONE_NUMBERS_SETUP.md

---

**Pro Tip**: Firebase test phone numbers give you the complete authentication experience without any SMS costs or delays!
