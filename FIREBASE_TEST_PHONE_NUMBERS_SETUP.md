# Firebase Test Phone Numbers Setup

This guide will help you set up Firebase test phone numbers for authentication testing without sending real SMS codes.

## Step 1: Configure Test Phone Numbers in Firebase Console

1. **Go to Firebase Console**: https://console.firebase.google.com/project/apex-21cd0/authentication/providers

2. **Navigate to Authentication → Sign-in method**

3. **Click on "Phone" provider** (if not already enabled)

4. **Scroll down to "Test phone numbers" section**

5. **Add test phone numbers** with verification codes:

   | Phone Number | Verification Code |
   |--------------|-------------------|
   | +91 9876543210 | 123456 |
   | +91 9876543211 | 654321 |
   | +91 9876543212 | 111111 |
   | +91 9876543213 | 222222 |
   | +91 9876543214 | 333333 |

6. **Click "Save"**

## Step 2: Update AuthManager for Test Phone Numbers

The AuthManager has been updated to handle Firebase test phone numbers automatically. When you use a test phone number:

- **No real SMS will be sent**
- **The verification code will always be the one you set in Firebase Console**
- **Authentication will work immediately**

## Step 3: Testing with Test Phone Numbers

### Option 1: Use Test Phone Numbers in Login Screen
1. **Enter a test phone number** (e.g., `9876543210`)
2. **Click "Send OTP"**
3. **Enter the corresponding verification code** (e.g., `123456`)
4. **Click "Verify"**

### Option 2: Use Debug Sign-in (Current Method)
1. **Click "Debug: Sign in as test user"** button
2. **Automatically signs in as `test_user_debug`**

## Step 4: Firebase Console Test Phone Number Configuration

### Required Test Numbers for Development:

```
Phone Number: +919999999999
Verification Code: 123456
Description: Test user (already configured)
```

## Step 5: Create Test Data in Firestore

After setting up test phone numbers, you'll need to create corresponding test data in Firestore:

### MEMBERSHIP Collection Test Data:

```json
// Document ID: membership_001
{
  "userID": "+919999999999",
  "orgID": "org_001",
  "orgName": "Test Organization 1",
  "role": 0,
  "isActive": true,
  "createdAt": "2024-01-01T00:00:00Z"
}
```

### SCH_ORDERS Collection Test Data:

```json
// Document ID: order_001
{
  "orderNumber": "ORD-001",
  "orgID": "org_001",
  "customerName": "Test Customer 1",
  "customerPhone": "+919876543300",
  "vehicleNumber": "KA-01-TEST-001",
  "driverName": "Test Driver 1",
  "driverPhone": "+919876543301",
  "clientName": "Test Client 1",
  "clientPhone": "+919876543302",
  "regionName": "Bangalore Central",
  "productName": "Test Product 1",
  "productQuant": 100,
  "productUnitPrice": 350.0,
  "total": 35000.0,
  "toAccount": "CASH",
  "paymentStatus": false,
  "dispatchStatus": false,
  "deliveryStatus": false,
  "deliveryDate": "2024-01-15T00:00:00Z",
  "totalQuantity": 100,
  "totalValue": 35000.0,
  "orderDate": "2024-01-15T00:00:00Z"
}
```

## Benefits of Using Firebase Test Phone Numbers

1. **No SMS Costs**: No charges for test verifications
2. **Instant Testing**: Immediate verification without waiting for SMS
3. **Reliable Testing**: Always works regardless of network conditions
4. **Development Friendly**: Perfect for development and testing
5. **Production Ready**: Same authentication flow as production

## Troubleshooting

### Test Phone Number Not Working
1. **Check Firebase Console**: Verify the phone number and code are correctly set
2. **Check Format**: Ensure phone number includes country code (+91)
3. **Check Code**: Use the exact verification code from Firebase Console
4. **Check Internet**: Ensure device has internet connection

### Firestore Index Still Needed
Even with test phone numbers, you'll still need the Firestore index for MEMBERSHIP queries:
- Go to: https://console.firebase.google.com/v1/r/project/apex-21cd0/firestore/indexes
- Create the composite index as shown in the error message

### Test Data Not Loading
1. **Check Firestore Rules**: Ensure read access to MEMBERSHIP collection
2. **Check User ID**: Ensure userID in MEMBERSHIP matches the authenticated phone number
3. **Check isActive**: Ensure isActive is set to true for test memberships

## Next Steps

1. **Configure test phone numbers** in Firebase Console
2. **Create test data** in Firestore collections
3. **Test authentication** with different test numbers
4. **Verify organization selection** works with test data
5. **Test dashboard** displays orders correctly

This setup will give you a complete testing environment without any SMS costs or delays!
