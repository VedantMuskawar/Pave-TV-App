# Add Test Data in Firebase Console - Step by Step

## 🎯 Problem
Your app is working but showing "Successfully fetched 0 memberships" because there's no test data in Firestore for your phone number `+919999999999`.

## 🚀 Solution: Add Test Data in Firebase Console

### Step 1: Open Firestore Database
1. Go to: https://console.firebase.google.com/project/apex-21cd0/firestore
2. Click **"Start collection"** (if no collections exist) or navigate to existing collections

### Step 2: Create MEMBERSHIP Collection
1. **Collection ID**: `MEMBERSHIP`
2. **Click "Next"**

### Step 3: Add First Document
1. **Document ID**: `membership_test_9999` (or leave auto-generated)
2. **Add these fields**:

| Field | Type | Value |
|-------|------|-------|
| `userID` | string | `+919999999999` |
| `orgID` | string | `org_001` |
| `orgName` | string | `Test Organization` |
| `role` | number | `0` |
| `isActive` | boolean | `true` |
| `createdAt` | timestamp | `2024-01-15T00:00:00Z` |
| `updatedAt` | timestamp | `2024-01-15T00:00:00Z` |

3. **Click "Save"**

### Step 4: Create SCH_ORDERS Collection
1. **Collection ID**: `SCH_ORDERS`
2. **Click "Next"**

### Step 5: Add First Order Document
1. **Document ID**: `order_001` (or leave auto-generated)
2. **Add these fields**:

| Field | Type | Value |
|-------|------|-------|
| `orderNumber` | string | `ORD-001` |
| `orgID` | string | `org_001` |
| `customerName` | string | `Test Customer 1` |
| `customerPhone` | string | `+919876543300` |
| `vehicleNumber` | string | `KA-01-TEST-001` |
| `driverName` | string | `Test Driver 1` |
| `driverPhone` | string | `+919876543301` |
| `clientName` | string | `Test Client 1` |
| `clientPhone` | string | `+919876543302` |
| `regionName` | string | `Bangalore Central` |
| `productName` | string | `Construction Cement` |
| `productQuant` | number | `100` |
| `productUnitPrice` | number | `350.0` |
| `total` | number | `35000.0` |
| `toAccount` | string | `CASH` |
| `paymentStatus` | boolean | `false` |
| `dispatchStatus` | boolean | `false` |
| `deliveryStatus` | boolean | `false` |
| `deliveryDate` | timestamp | `2024-01-15T00:00:00Z` |
| `totalQuantity` | number | `100` |
| `totalValue` | number | `35000.0` |
| `orderDate` | timestamp | `2024-01-15T00:00:00Z` |
| `createdAt` | timestamp | `2024-01-15T00:00:00Z` |
| `updatedAt` | timestamp | `2024-01-15T00:00:00Z` |

3. **Click "Save"**

### Step 6: Add Second Order Document
1. **Click "Start collection"** again or **"Add document"**
2. **Document ID**: `order_002` (or leave auto-generated)
3. **Add these fields**:

| Field | Type | Value |
|-------|------|-------|
| `orderNumber` | string | `ORD-002` |
| `orgID` | string | `org_001` |
| `customerName` | string | `Test Customer 2` |
| `customerPhone` | string | `+919876543301` |
| `vehicleNumber` | string | `KA-01-TEST-002` |
| `driverName` | string | `Test Driver 2` |
| `driverPhone` | string | `+919876543302` |
| `clientName` | string | `Test Client 2` |
| `clientPhone` | string | `+919876543303` |
| `regionName` | string | `Bangalore South` |
| `productName` | string | `Steel Rods` |
| `productQuant` | number | `50` |
| `productUnitPrice` | number | `500.0` |
| `total` | number | `25000.0` |
| `toAccount` | string | `ACCOUNT` |
| `paymentStatus` | boolean | `true` |
| `dispatchStatus` | boolean | `true` |
| `deliveryStatus` | boolean | `false` |
| `deliveryDate` | timestamp | `2024-01-15T00:00:00Z` |
| `totalQuantity` | number | `50` |
| `totalValue` | number | `25000.0` |
| `orderDate` | timestamp | `2024-01-15T00:00:00Z` |
| `createdAt` | timestamp | `2024-01-15T00:00:00Z` |
| `updatedAt` | timestamp | `2024-01-15T00:00:00Z` |

4. **Click "Save"**

## 🧪 Test Your App Now

1. **Run your app** on Android TV
2. **Enter phone number**: `9999999999`
3. **Click "Send OTP"**
4. **Enter code**: `123456`
5. **Click "Verify"**
6. **You should now see**: "Test Organization" in the organization selection
7. **Select the organization**
8. **View dashboard** with 2 test orders

## 📊 Expected Results

- **Organization Selection**: 1 organization ("Test Organization")
- **Today's Summary**: 2 orders, 150 total quantity, ₹60,000 total value
- **Order Cards**: 2 orders with different colors:
  - Order 1: RED (Cash payment, not dispatched)
  - Order 2: BLUE (Dispatched but not delivered)

## 🔧 If Still Not Working

### Check Firestore Index
You might still need the Firestore composite index:
1. Go to: https://console.firebase.google.com/v1/r/project/apex-21cd0/firestore/indexes
2. Click "Create Index" for the provided URL

### Check Field Names
Make sure the field names in Firestore exactly match:
- `userID` (not `userId` or `user_id`)
- `orgID` (not `orgId` or `org_id`)
- `isActive` (not `is_active`)

### Check Data Types
- Numbers should be `number` type, not `string`
- Booleans should be `boolean` type
- Timestamps should be `timestamp` type

## ✅ Success!

Once you've added this test data, your app should work perfectly with:
- ✅ Real Firebase authentication
- ✅ Organization selection
- ✅ Dashboard with sample orders
- ✅ Complete D-pad navigation

The "Successfully fetched 0 memberships" message will change to "Successfully fetched 1 memberships" and you'll see your test organization!
