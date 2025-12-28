# SYOS System - Quick Start Guide

## Assignment 2 Testing Instructions

### Step 1: Compile the Project

```powershell
cd "C:\Users\ASUS\Desktop\SE Y3 S1\SYOS - Sem 2"
mvn clean compile
```

### Step 2: Start the Server

Open a new PowerShell terminal and run:

```powershell
cd "C:\Users\ASUS\Desktop\SE Y3 S1\SYOS - Sem 2"
mvn exec:java -Dexec.mainClass=com.syos.server.SyosServer -Dexec.args="8888 10 100"
```

**Leave this terminal running** - you should see:
```
============================================================
Starting SYOS Server on port 8888
============================================================
Server started successfully
Listening for client connections...
```

### Step 3: Launch the GUI Client

Open another new PowerShell terminal and run:

```powershell
cd "C:\Users\ASUS\Desktop\SE Y3 S1\SYOS - Sem 2"
mvn exec:java -Dexec.mainClass=com.syos.gui.POSTerminalGUI
```

A Swing GUI window will appear with a login screen.

**Login credentials:**
- Username: `cashier1`
- Password: `password`

### Step 4: Test the POS Terminal

1. After login, you'll see the main POS interface
2. **Add items to cart:**
   - Enter item code (e.g., `ITEM001`) in the "Item Code" field
   - Set quantity (default is 1)
   - Click "Add to Cart"
3. **Search for items:**
   - Click "Search" button
   - Enter item name (e.g., "Rice")
   - Select from results
4. **Checkout:**
   - Click "Checkout" button
   - Select payment method (CASH, CARD, or MOBILE)
   - Confirm payment

### Step 5: Test Multiple Concurrent Clients

Open 2-3 more PowerShell terminals and repeat Step 3 for each.

**Different users to test:**
- Terminal 1: Login as `cashier1`
- Terminal 2: Login as `cashier2`
- Terminal 3: Login as `admin`

**Test concurrent operations:**
- Have all clients search for items simultaneously
- Create bills at the same time
- Verify no data corruption

### Step 6: Run Load Test

Open another PowerShell terminal and run:

```powershell
cd "C:\Users\ASUS\Desktop\SE Y3 S1\SYOS - Sem 2"
mvn exec:java -Dexec.mainClass=com.syos.test.LoadTestClient -Dexec.args="localhost 8888 5 100"
```

**Parameters:**
- Server: localhost:8888
- Concurrent clients: 5
- Requests per client: 100
- Total requests: 500

**Expected results:**
```
============================================================
Load Test Results
============================================================
Duration: ~5-10 seconds
Total Requests: 500
Successful: >475 (>95%)
Throughput: 50-100 requests/second
Response Times:
  Avg: 50-150ms
  95th percentile: <300ms
============================================================
```

## Troubleshooting

### Server won't start
- **Error:** "Address already in use"
- **Solution:** Port 8888 is already occupied. Either:
  - Kill the existing process
  - Or change the port: `mvn exec:java -Dexec.mainClass=com.syos.server.SyosServer -Dexec.args="9999 10 100"`

### Client can't connect
- **Error:** "Failed to connect to server"
- **Solution:** 
  - Ensure server is running (Step 2)
  - Check firewall settings
  - Verify server is listening on port 8888

### Database connection failed
- **Error:** "Cannot connect to database"
- **Solution:**
  - Ensure MariaDB is running
  - Check `src/main/resources/database.properties`
  - Verify database schema is created

### Login fails
- **Error:** "Login failed: Invalid credentials"
- **Solution:**
  - Ensure users exist in database
  - Check credentials: cashier1/password
  - Run database seed script if needed

## File Structure Created

```
src/main/java/com/syos/
├── network/           # NEW - Network protocol
│   ├── Request.java
│   ├── Response.java
│   ├── RequestType.java
│   └── ResponseStatus.java
├── server/            # NEW - Server infrastructure
│   ├── SyosServer.java
│   ├── RequestQueueManager.java
│   ├── ServerRequestHandler.java
│   └── RequestHandler.java
├── client/            # NEW - Client connection
│   └── ServerConnection.java
├── gui/               # NEW - Swing GUI
│   └── POSTerminalGUI.java
└── test/              # NEW - Load testing
    └── LoadTestClient.java
```

## Assignment Requirements Checklist

- ✅ GUI interface (Swing - POSTerminalGUI)
- ✅ Concurrency (Multi-threaded server + thread pool)
- ✅ Automatic test clients (LoadTestClient)
- ✅ Multi-tier architecture (Client/Server/Database)
- ✅ No frameworks (Pure Java only)
- ✅ Clean Architecture maintained
- ✅ Documentation (README files)

## Next Steps for Report

The report should include:

1. **Architecture Diagrams**
   - Multi-tier architecture diagram
   - Clean Architecture layers diagram
   - Threading model diagram

2. **Concurrency Mechanisms**
   - Server-side: ExecutorService, BlockingQueue, ThreadPoolExecutor
   - Client-side: Swing EDT
   - Thread-safety: ConcurrentHashMap, synchronized methods

3. **Design Choices Justification**
   - Why three-layer concurrency?
   - Why request queue?
   - Why pure Java Swing over JavaFX?
   - Why sockets over REST/gRPC?

4. **Testing Results**
   - Load test screenshots
   - Response time graphs
   - Concurrent client screenshots
   - Success rate under load

5. **Code Samples**
   - Request/Response protocol
   - Thread pool configuration
   - GUI event handling
   - Session management

## Tips for Demo

1. Start server first, then clients
2. Show multiple GUI instances running simultaneously
3. Run load test while GUI clients are active
4. Show server console output (request logging)
5. Show database changes in real-time
6. Demonstrate graceful error handling (disconnect client)

---

**Good luck with your assignment!** 🚀
