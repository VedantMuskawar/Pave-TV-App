# Quick Firebase Data Fix - 2 Minutes

## 🎯 Problem
Your app shows "Successfully fetched 0 memberships" because the Firestore document doesn't match what the app is looking for.

## 🚀 Solution: Add Test Data in Firebase Console

### Step 1: Go to Firestore Console
1. Open: https://console.firebase.google.com/project/apex-21cd0/firestore
2. Click **"Start collection"** or go to existing collections

### Step 2: Create MEMBERSHIP Document
1. **Collection ID**: `MEMBERSHIP`
2. **Document ID**: `test_membership_001` (or any unique ID)
3. **Add these EXACT fields**:

| Field Name | Type | Value |
|------------|------|-------|
| `userID` | string | `WOUE7OitsnR9QnGJplUO6YdMTK53` |
| `orgID` | string | `K4Q6vPOuTcLPtlcEwdw0` |
| `orgName` | string | `LIT` |
| `role` | number | `0` |
| `isActive` | boolean | `true` |
| `createdAt` | timestamp | `2024-01-15T00:00:00Z` |

4. **Click "Save"**

### Step 3: Test Your App
1. **Run your app** on Android TV
2. **Enter phone**: `9999999999`
3. **Click "Send OTP"**
4. **Enter code**: `123456`
5. **Click "Verify"**

## ✅ Expected Result
- **Before**: "Successfully fetched 0 memberships"
- **After**: "Successfully fetched 1 memberships" → "LIT" organization appears

## 🔍 Why This Works
Your existing Firestore document has the right data, but the app is looking for:
- `userID`: `WOUE7OitsnR9QnGJplUO6YdMTK53` (Firebase UID format)
- `isActive`: `true`

The document you showed earlier has the correct `userID` but might be missing the `isActive` field or have a different collection name.

## 🚨 Important Notes
- **GoogleApiManager errors are NORMAL** - they don't affect your app
- **Focus on the "0 memberships" message** - that's the real issue
- **The authentication is working perfectly** - just need the right data structure

## 🎯 Quick Test
Once you add the test data, you should see:
1. Organization selection screen shows "LIT"
2. You can select it and go to dashboard
3. The app works end-to-end

**This will take 2 minutes to fix!** 🚀
