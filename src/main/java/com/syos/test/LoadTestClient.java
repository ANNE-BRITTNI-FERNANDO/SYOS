package com.syos.test;

import com.syos.client.ServerConnection;
import com.syos.network.*;
import com.syos.util.ApplicationLogger;

import java.math.BigDecimal;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Random;

/**
 * Automated test client for SYOS Server load testing.
 * Simulates multiple concurrent clients making rapid async requests.
 * 
 * Purpose:
 * - Test server concurrency under load
 * - Verify request queue handles multiple clients
 * - Measure response times and throughput
 * - Validate data integrity under concurrent access
 * 
 * Features:
 * - Multiple concurrent client threads
 * - Rapid async request generation
 * - Statistical reporting (response times, success rate, etc.)
 * - Configurable load parameters
 */
public class LoadTestClient {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    
    private final String serverHost;
    private final int serverPort;
    private final int numClients;
    private final int requestsPerClient;
    private final ExecutorService executor;
    
    // Statistics
    private final AtomicInteger totalRequests = new AtomicInteger(0);
    private final AtomicInteger successfulRequests = new AtomicInteger(0);
    private final AtomicInteger failedRequests = new AtomicInteger(0);
    private final ConcurrentLinkedQueue<Long> responseTimes = new ConcurrentLinkedQueue<>();
    
    // Test credentials
    private static final String[] TEST_USERS = {"cashier1", "cashier2", "admin"};
    private static final String TEST_PASSWORD = "password";
    private static final String[] TEST_ITEMS = {
        "ITEM001", "ITEM002", "ITEM003", "ITEM004", "ITEM005",
        "ITEM006", "ITEM007", "ITEM008", "ITEM009", "ITEM010"
    };
    
    public LoadTestClient(String serverHost, int serverPort, int numClients, int requestsPerClient) {
        this.serverHost = serverHost;
        this.serverPort = serverPort;
        this.numClients = numClients;
        this.requestsPerClient = requestsPerClient;
        this.executor = Executors.newFixedThreadPool(numClients);
    }
    
    /**
     * Run the load test.
     */
    public void runTest() {
        logger.info("=".repeat(60));
        logger.info("Starting Load Test");
        logger.info("Server: {}:{}", serverHost, serverPort);
        logger.info("Clients: {}", numClients);
        logger.info("Requests per client: {}", requestsPerClient);
        logger.info("Total requests: {}", numClients * requestsPerClient);
        logger.info("=".repeat(60));
        
        long startTime = System.currentTimeMillis();
        
        // Create and submit client tasks
        CountDownLatch latch = new CountDownLatch(numClients);
        for (int i = 0; i < numClients; i++) {
            final int clientId = i + 1;
            executor.submit(() -> runClientTest(clientId, latch));
        }
        
        // Wait for all clients to complete
        try {
            latch.await();
        } catch (InterruptedException e) {
            logger.error("Test interrupted", e);
            Thread.currentThread().interrupt();
        }
        
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        
        // Shutdown executor
        executor.shutdown();
        
        // Print statistics
        printStatistics(duration);
    }
    
    /**
     * Run test for a single client.
     */
    private void runClientTest(int clientId, CountDownLatch latch) {
        logger.info("Client-{} starting test", clientId);
        
        ServerConnection connection = new ServerConnection(serverHost, serverPort);
        Random random = new Random();
        
        try {
            // Connect to server
            if (!connection.connect()) {
                logger.error("Client-{} failed to connect", clientId);
                failedRequests.addAndGet(requestsPerClient);
                return;
            }
            
            // Login
            String username = TEST_USERS[clientId % TEST_USERS.length];
            if (!login(connection, username, clientId)) {
                logger.error("Client-{} failed to login", clientId);
                failedRequests.addAndGet(requestsPerClient);
                return;
            }
            
            // Send requests
            for (int i = 0; i < requestsPerClient; i++) {
                long requestStart = System.currentTimeMillis();
                
                // Randomly choose operation
                int operation = random.nextInt(5);
                boolean success = false;
                
                switch (operation) {
                    case 0:
                        success = testGetItem(connection, clientId);
                        break;
                    case 1:
                        success = testSearchItems(connection, clientId);
                        break;
                    case 2:
                        success = testCreateBill(connection, clientId);
                        break;
                    case 3:
                        success = testGetStock(connection, clientId);
                        break;
                    case 4:
                        success = testPing(connection, clientId);
                        break;
                }
                
                long requestEnd = System.currentTimeMillis();
                long responseTime = requestEnd - requestStart;
                
                responseTimes.add(responseTime);
                totalRequests.incrementAndGet();
                
                if (success) {
                    successfulRequests.incrementAndGet();
                } else {
                    failedRequests.incrementAndGet();
                }
                
                // Small random delay between requests (0-50ms)
                Thread.sleep(random.nextInt(50));
            }
            
            // Logout
            logout(connection, clientId);
            
        } catch (InterruptedException e) {
            logger.error("Client-{} interrupted", clientId);
            Thread.currentThread().interrupt();
        } finally {
            connection.disconnect();
            latch.countDown();
            logger.info("Client-{} completed test", clientId);
        }
    }
    
    /**
     * Test login operation.
     */
    private boolean login(ServerConnection connection, String username, int clientId) {
        Request request = new Request(RequestType.LOGIN, "authenticate");
        request.addParameter("username", username);
        request.addParameter("password", TEST_PASSWORD);
        
        Response response = connection.sendRequest(request);
        
        if (response.getStatus() == ResponseStatus.SUCCESS) {
            String sessionToken = (String) response.getData("sessionToken");
            connection.setSessionToken(sessionToken);
            logger.debug("Client-{} logged in as {}", clientId, username);
            return true;
        } else {
            logger.error("Client-{} login failed: {}", clientId, response.getMessage());
            return false;
        }
    }
    
    /**
     * Test logout operation.
     */
    private void logout(ServerConnection connection, int clientId) {
        Request request = new Request(RequestType.LOGOUT, "logout");
        connection.sendRequest(request);
        logger.debug("Client-{} logged out", clientId);
    }
    
    /**
     * Test get item operation.
     */
    private boolean testGetItem(ServerConnection connection, int clientId) {
        Random random = new Random();
        String itemCode = TEST_ITEMS[random.nextInt(TEST_ITEMS.length)];
        
        Request request = new Request(RequestType.GET_ITEM, "getByCode");
        request.addParameter("itemCode", itemCode);
        
        Response response = connection.sendRequest(request);
        
        logger.debug("Client-{} GET_ITEM {}: {}", 
                clientId, itemCode, response.getStatus());
        
        return response.getStatus() == ResponseStatus.SUCCESS;
    }
    
    /**
     * Test search items operation.
     */
    private boolean testSearchItems(ServerConnection connection, int clientId) {
        String[] searchTerms = {"Rice", "Flour", "Sugar", "Tea", "Milk"};
        Random random = new Random();
        String searchTerm = searchTerms[random.nextInt(searchTerms.length)];
        
        Request request = new Request(RequestType.SEARCH_ITEMS, "searchByName");
        request.addParameter("name", searchTerm);
        
        Response response = connection.sendRequest(request);
        
        logger.debug("Client-{} SEARCH_ITEMS '{}': {}", 
                clientId, searchTerm, response.getStatus());
        
        return response.getStatus() == ResponseStatus.SUCCESS;
    }
    
    /**
     * Test create bill operation.
     */
    private boolean testCreateBill(ServerConnection connection, int clientId) {
        Request request = new Request(RequestType.CREATE_BILL, "create");
        request.addParameter("processedByUsername", "cashier1");
        
        Response response = connection.sendRequest(request);
        
        logger.debug("Client-{} CREATE_BILL: {}", 
                clientId, response.getStatus());
        
        return response.getStatus() == ResponseStatus.SUCCESS;
    }
    
    /**
     * Test get stock operation.
     */
    private boolean testGetStock(ServerConnection connection, int clientId) {
        Random random = new Random();
        String itemCode = TEST_ITEMS[random.nextInt(TEST_ITEMS.length)];
        
        Request request = new Request(RequestType.GET_STOCK, "getCurrentStock");
        request.addParameter("itemCode", itemCode);
        
        Response response = connection.sendRequest(request);
        
        logger.debug("Client-{} GET_STOCK {}: {}", 
                clientId, itemCode, response.getStatus());
        
        return response.getStatus() == ResponseStatus.SUCCESS;
    }
    
    /**
     * Test ping operation.
     */
    private boolean testPing(ServerConnection connection, int clientId) {
        Request request = new Request(RequestType.PING, "ping");
        
        Response response = connection.sendRequest(request);
        
        logger.debug("Client-{} PING: {}", clientId, response.getStatus());
        
        return response.getStatus() == ResponseStatus.SUCCESS;
    }
    
    /**
     * Print test statistics.
     */
    private void printStatistics(long duration) {
        logger.info("");
        logger.info("=".repeat(60));
        logger.info("Load Test Results");
        logger.info("=".repeat(60));
        
        int total = totalRequests.get();
        int successful = successfulRequests.get();
        int failed = failedRequests.get();
        
        double successRate = total > 0 ? (successful * 100.0 / total) : 0.0;
        double throughput = total > 0 ? (total * 1000.0 / duration) : 0.0;
        
        logger.info("Duration: {} ms ({} seconds)", duration, duration / 1000.0);
        logger.info("Total Requests: {}", total);
        logger.info("Successful: {} ({:.2f}%)", successful, successRate);
        logger.info("Failed: {} ({:.2f}%)", failed, 100.0 - successRate);
        logger.info("Throughput: {:.2f} requests/second", throughput);
        
        // Response time statistics
        if (!responseTimes.isEmpty()) {
            long[] times = responseTimes.stream()
                    .mapToLong(Long::longValue)
                    .sorted()
                    .toArray();
            
            long min = times[0];
            long max = times[times.length - 1];
            long avg = (long) responseTimes.stream()
                    .mapToLong(Long::longValue)
                    .average()
                    .orElse(0.0);
            long median = times[times.length / 2];
            long p95 = times[(int) (times.length * 0.95)];
            long p99 = times[(int) (times.length * 0.99)];
            
            logger.info("");
            logger.info("Response Times (ms):");
            logger.info("  Min: {}", min);
            logger.info("  Max: {}", max);
            logger.info("  Avg: {}", avg);
            logger.info("  Median: {}", median);
            logger.info("  95th percentile: {}", p95);
            logger.info("  99th percentile: {}", p99);
        }
        
        logger.info("=".repeat(60));
    }
    
    /**
     * Main method to run load test.
     */
    public static void main(String[] args) {
        String serverHost = "localhost";
        int serverPort = 8888;
        int numClients = 5;
        int requestsPerClient = 100;
        
        // Parse command line arguments
        if (args.length >= 1) {
            serverHost = args[0];
        }
        if (args.length >= 2) {
            try {
                serverPort = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                logger.error("Invalid port number, using default: 8888");
            }
        }
        if (args.length >= 3) {
            try {
                numClients = Integer.parseInt(args[2]);
            } catch (NumberFormatException e) {
                logger.error("Invalid number of clients, using default: 5");
            }
        }
        if (args.length >= 4) {
            try {
                requestsPerClient = Integer.parseInt(args[3]);
            } catch (NumberFormatException e) {
                logger.error("Invalid requests per client, using default: 100");
            }
        }
        
        // Run test
        LoadTestClient loadTest = new LoadTestClient(serverHost, serverPort, numClients, requestsPerClient);
        loadTest.runTest();
    }
}
