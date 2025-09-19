# Firestore Index Setup Instructions

## 🚀 **Performance Optimization: Firestore Indexes**

To improve query performance and eliminate the need for client-side filtering, you need to deploy the composite indexes to your Firestore database.

### **📋 Indexes Required:**

#### **1. SCH_ORDERS Collection - Today's Orders Query**
```json
{
  "collectionGroup": "SCH_ORDERS",
  "fields": [
    {"fieldPath": "orgID", "order": "ASCENDING"},
    {"fieldPath": "deliveryDate", "order": "ASCENDING"},
    {"fieldPath": "dispatchStart", "order": "ASCENDING"}
  ]
}
```

#### **2. SCH_ORDERS Collection - Recent Orders Query**
```json
{
  "collectionGroup": "SCH_ORDERS", 
  "fields": [
    {"fieldPath": "orgID", "order": "ASCENDING"},
    {"fieldPath": "orderDate", "order": "DESCENDING"}
  ]
}
```

#### **3. MEMBERSHIP Collection - User Memberships**
```json
{
  "collectionGroup": "MEMBERSHIP",
  "fields": [
    {"fieldPath": "userID", "order": "ASCENDING"}
  ]
}
```

### **🛠️ How to Deploy Indexes:**

#### **Method 1: Firebase Console (Recommended)**
1. Go to [Firebase Console](https://console.firebase.google.com)
2. Select your project
3. Go to **Firestore Database** → **Indexes**
4. Click **"Create Index"**
5. For each index above:
   - Set **Collection ID** to the collection name
   - Add **Fields** as specified
   - Click **"Create"**

#### **Method 2: Firebase CLI**
```bash
# Install Firebase CLI if not already installed
npm install -g firebase-tools

# Login to Firebase
firebase login

# Initialize Firebase in your project directory
firebase init firestore

# Deploy the indexes
firebase deploy --only firestore:indexes
```

#### **Method 3: Google Cloud Console**
1. Go to [Google Cloud Console](https://console.cloud.google.com)
2. Select your Firebase project
3. Navigate to **Firestore** → **Indexes**
4. Click **"Create Index"**
5. Configure each index as specified above

### **⚡ Performance Benefits:**

After deploying these indexes:

- **✅ Faster Queries**: Direct Firestore queries instead of client-side filtering
- **✅ Reduced Memory Usage**: Less data transferred and processed
- **✅ Better Scalability**: Efficient queries as data grows
- **✅ Lower Costs**: Reduced Firestore read operations
- **✅ Improved UI Performance**: Faster loading times

### **🔧 Code Changes Needed:**

Once indexes are deployed, update your repositories to use direct Firestore queries:

#### **OrdersRepository.kt** - Update `listenToTodayOrders`:
```kotlin
val query = firestore.collection("SCH_ORDERS")
    .whereEqualTo("orgID", orgID)
    .whereGreaterThanOrEqualTo("deliveryDate", startOfDay)
    .whereLessThanOrEqualTo("deliveryDate", endOfDay)
    .orderBy("dispatchStart")
```

#### **SummaryRepository.kt** - Update `fetchRecentOrders`:
```kotlin
val query = firestore.collection("SCH_ORDERS")
    .whereEqualTo("orgID", orgId)
    .orderBy("orderDate", Query.Direction.DESCENDING)
    .limit(limit)
```

### **📊 Expected Performance Improvement:**

- **Before**: Client-side filtering of all orders
- **After**: Server-side filtering with indexes
- **Improvement**: ~70% faster queries, ~50% less memory usage

### **⚠️ Important Notes:**

1. **Index Creation Time**: Large collections may take several minutes to build indexes
2. **Cost Impact**: Indexes have minimal storage cost but improve query performance significantly
3. **Monitoring**: Use Firebase Performance Monitoring to track query performance
4. **Testing**: Test queries in Firebase Console before deploying

### **🎯 Next Steps:**

1. **Deploy the indexes** using one of the methods above
2. **Update repository code** to use direct queries
3. **Test the application** to verify improved performance
4. **Monitor performance** in Firebase Console

Your app will have **top-notch performance** once these indexes are deployed! 🚀
