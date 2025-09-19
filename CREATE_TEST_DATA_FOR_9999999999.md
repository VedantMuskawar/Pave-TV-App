# Create Test Data for Phone Number 9999999999

Since you already have the Firebase test phone number `+919999999999` with OTP `123456`, you just need to create the corresponding test data in Firestore.

## 🚀 Quick Setup (2 minutes)

### 1. Create MEMBERSHIP Document

**Collection**: `MEMBERSHIP`  
**Document ID**: `membership_test_9999`

```json
{
  "userID": "+919999999999",
  "orgID": "org_001",
  "orgName": "Test Organization",
  "role": 0,
  "isActive": true,
  "createdAt": "2024-01-15T00:00:00Z",
  "updatedAt": "2024-01-15T00:00:00Z"
}
```

### 2. Create SCH_ORDERS Documents

**Collection**: `SCH_ORDERS`  
**Document ID**: `order_001`

```json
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
  "productName": "Construction Cement",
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
  "orderDate": "2024-01-15T00:00:00Z",
  "createdAt": "2024-01-15T00:00:00Z",
  "updatedAt": "2024-01-15T00:00:00Z"
}
```

**Document ID**: `order_002`

```json
{
  "orderNumber": "ORD-002",
  "orgID": "org_001",
  "customerName": "Test Customer 2",
  "customerPhone": "+919876543301",
  "vehicleNumber": "KA-01-TEST-002",
  "driverName": "Test Driver 2",
  "driverPhone": "+919876543302",
  "clientName": "Test Client 2",
  "clientPhone": "+919876543303",
  "regionName": "Bangalore South",
  "productName": "Steel Rods",
  "productQuant": 50,
  "productUnitPrice": 500.0,
  "total": 25000.0,
  "toAccount": "ACCOUNT",
  "paymentStatus": true,
  "dispatchStatus": true,
  "deliveryStatus": false,
  "deliveryDate": "2024-01-15T00:00:00Z",
  "totalQuantity": 50,
  "totalValue": 25000.0,
  "orderDate": "2024-01-15T00:00:00Z",
  "createdAt": "2024-01-15T00:00:00Z",
  "updatedAt": "2024-01-15T00:00:00Z"
}
```

## 🧪 Test Your Setup

1. **Run your app** on Android TV
2. **Enter phone number**: `9999999999`
3. **Click "Send OTP"**
4. **Enter code**: `123456`
5. **Click "Verify"**
6. **Select organization**: "Test Organization"
7. **View dashboard** with 2 test orders

## 📊 Expected Results

- **Today's Summary**: 2 orders, 150 total quantity, ₹60,000 total value
- **Order Cards**: 2 orders displayed with different statuses
- **Color Coding**: 
  - Order 1: RED (Cash payment, not dispatched)
  - Order 2: BLUE (Dispatched but not delivered)

## 🔧 Troubleshooting

### Still getting "No organizations found"?
- Check that `userID` in MEMBERSHIP exactly matches `+919999999999`
- Ensure `isActive` is set to `true`
- Verify the Firestore index is created

### Orders not showing?
- Check that `orgID` in SCH_ORDERS matches the MEMBERSHIP `orgID`
- Ensure `deliveryDate` is today's date
- Verify the Firestore index is created

### Firestore Index Still Needed?
Create the composite index:
- Go to: https://console.firebase.google.com/v1/r/project/apex-21cd0/firestore/indexes
- Click "Create Index" for the provided URL

## ✅ Success!

Once you've created this test data, you'll have a fully functional test environment with:
- ✅ Real Firebase authentication
- ✅ Organization selection
- ✅ Dashboard with sample orders
- ✅ Complete D-pad navigation

Perfect for testing your Android TV app!
