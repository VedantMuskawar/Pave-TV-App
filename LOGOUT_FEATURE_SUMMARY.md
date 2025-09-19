# Logout Feature Added to Organization Selection Screen

## ✅ What's Been Added

### 1. Logout Button in OrgSelectScreen
- **Location**: Top-right corner of the Organization Selection screen
- **Design**: Red outlined button with door emoji (🚪) and "Logout" text
- **TV-Friendly**: Large, focusable button optimized for remote navigation
- **Styling**: Error color scheme with red border for clear visual indication

### 2. Logout Functionality
When the logout button is clicked, it:
1. **Signs out** the user from Firebase Authentication (`authManager.signOut()`)
2. **Clears** the selected organization from SharedPreferences (`membershipRepository.clearSelectedOrganization()`)
3. **Navigates** back to the Login screen
4. **Clears** the navigation stack to prevent back navigation to authenticated screens

### 3. Navigation Integration
- **Updated `OrgSelectScreen.kt`**: Added `onNavigateToLogin` parameter
- **Updated `SimpleMainActivity.kt`**: Added logout navigation callback
- **Proper navigation flow**: Logout clears the back stack and takes user to login

## 🎮 TV Remote Navigation

### Focus Management
- **Logout button** is fully focusable with D-pad navigation
- **Visual focus indicators**: Scale and shadow effects when focused
- **Focus order**: Logout button → Organization cards → Other elements

### Button Styling
```kotlin
OutlinedButton(
    onClick = { /* logout logic */ },
    modifier = Modifier
        .height(56.dp)
        .buttonFocusable(logoutButtonFocusRequester),
    colors = ButtonDefaults.outlinedButtonColors(
        contentColor = MaterialTheme.colorScheme.error
    ),
    border = BorderStroke(2.dp, MaterialTheme.colorScheme.error)
) {
    Text(
        text = "🚪 Logout",
        fontSize = 20.sp,
        fontWeight = FontWeight.Medium
    )
}
```

## 🔄 User Flow

### Before Logout
1. User is authenticated with Firebase
2. User sees organization selection screen
3. User can select an organization or logout

### After Logout
1. User clicks logout button
2. Firebase authentication is cleared
3. Selected organization data is cleared
4. User is taken to login screen
5. User must re-authenticate to access the app

## 🧪 Testing the Feature

### Steps to Test
1. **Run the app** on Android TV
2. **Log in** with test phone number `9999999999` (code: `123456`)
3. **Navigate to** Organization Selection screen
4. **Use D-pad** to focus on the logout button (top-right)
5. **Press center** to logout
6. **Verify** you're taken back to login screen
7. **Verify** you need to re-authenticate

### Expected Behavior
- ✅ Logout button appears in top-right corner
- ✅ Button is focusable with D-pad
- ✅ Visual focus indicators work (scale + shadow)
- ✅ Clicking logout clears authentication
- ✅ Navigation returns to login screen
- ✅ Back button doesn't return to authenticated screens

## 📱 UI Layout

```
┌─────────────────────────────────────────────────────────┐
│                                    [🚪 Logout]          │
│                                                         │
│                    Select Organization                   │
│                                                         │
│              Signed in as: WOUE7Oits...                 │
│                                                         │
│  ┌─────────────────┐  ┌─────────────────┐              │
│  │   LIT Org       │  │  Other Org      │              │
│  │   ID: K4Q6v...  │  │  ID: ...        │              │
│  │   Role: Admin   │  │  Role: ...      │              │
│  └─────────────────┘  └─────────────────┘              │
│                                                         │
└─────────────────────────────────────────────────────────┘
```

## 🔧 Technical Implementation

### Key Changes Made
1. **`OrgSelectScreen.kt`**:
   - Added `onNavigateToLogin` parameter
   - Added logout button with proper styling
   - Added focus management for logout button

2. **`SimpleMainActivity.kt`**:
   - Added logout navigation callback
   - Proper navigation stack management

### Dependencies
- Uses existing `AuthManager` for sign-out functionality
- Uses existing `MembershipRepository` for clearing organization data
- Uses existing `FocusUtils` for TV-friendly focus management

## 🎯 Benefits

1. **User Control**: Users can easily sign out and switch accounts
2. **Security**: Proper session cleanup prevents unauthorized access
3. **TV-Optimized**: Large, focusable button perfect for remote navigation
4. **Clear Visual**: Red color scheme clearly indicates logout action
5. **Proper Navigation**: Clean navigation flow without back stack issues

## 🚀 Ready to Use

The logout feature is now fully integrated and ready for testing. Users can easily sign out from the organization selection screen and will be properly redirected to the login screen with all authentication data cleared.
