package com.syos.test;

import com.syos.client.ServerConnection;
import com.syos.network.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.Random;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Automatic Test Client 1 - Sends rapid asynchronous requests to test server concurrency.
 * This client simulates heavy load with multiple concurrent operations.
 */
public class AutomaticTestClient1 {
    
    private static final Logger logger = LoggerFactory.getLogger("TEST_CLIENT_1");
    private static final int NUM_THREADS = 20;
    private static final int REQUESTS_PER_THREAD = 50;
    private static final String[] ITEM_CODES = {"SNK001", "SNK002", "SNK003", "BVG001", "BVG002"};
    
    private static AtomicInteger successCount = new AtomicInteger(0);
    private static AtomicInteger errorCount = new AtomicInteger(0);
    
    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "localhost";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 8889;
        
        logger.info("=== AUTOMATIC TEST CLIENT 1 STARTED ===");
        logger.info("Connecting to server: {}:{}", host, port);
        logger.info("Configuration: {} threads, {} requests per thread = {} total requests",
                NUM_THREADS, REQUESTS_PER_THREAD, NUM_THREADS * REQUESTS_PER_THREAD);
        
        try {
            ServerConnection connection = new ServerConnection(host, port);
            logger.info("Connected to server successfully");
            
            // Login first
            Request loginReq = new Request(RequestType.LOGIN, "authenticate");
            loginReq.addParameter("username", "admin");
            loginReq.addParameter("password", "admin123");
            Response loginResp = connection.sendRequest(loginReq);
            
            if (loginResp.getStatus() != ResponseStatus.SUCCESS) {
                logger.error("Login failed: {}", loginResp.getMessage());
                return;
            }
            
            logger.info("Login successful");
            
            // Create thread pool for concurrent requests
            ExecutorService executor = Executors.newFixedThreadPool(NUM_THREADS);
            CountDownLatch latch = new CountDownLatch(NUM_THREADS * REQUESTS_PER_THREAD);
            long startTime = System.currentTimeMillis();
            
            logger.info("Starting concurrent request storm...");
            
            // Submit concurrent tasks
            for (int t = 0; t < NUM_THREADS; t++) {
                final int threadId = t;
                executor.submit(() -> {
                    Random random = new Random();
                    for (int i = 0; i < REQUESTS_PER_THREAD; i++) {
                        try {
                            // Mix different types of requests
                            switch (i % 5) {
                                case 0:
                                    testGetItem(connection, random, threadId, i);
                                    break;
                                case 1:
                                    testListProducts(connection, threadId, i);
                                    break;
                                case 2:
                                    testInventoryQuery(connection, random, threadId, i);
                                    break;
                                case 3:
                                    testCreateAndCancelBill(connection, random, threadId, i);
                                    break;
                                case 4:
                                    testGetBatchesByItem(connection, random, threadId, i);
                                    break;
                            }
                            successCount.incrementAndGet();
                        } catch (Exception e) {
                            errorCount.incrementAndGet();
                            logger.error("Thread {} Request {} failed: {}", threadId, i, e.getMessage());
                        } finally {
                            latch.countDown();
                        }
                    }
                });
            }
            
            // Wait for all requests to complete
            latch.await();
            long endTime = System.currentTimeMillis();
            
            executor.shutdown();
            executor.awaitTermination(5, TimeUnit.SECONDS);
            
            // Print statistics
            long duration = endTime - startTime;
            int totalRequests = NUM_THREADS * REQUESTS_PER_THREAD;
            double requestsPerSecond = (totalRequests * 1000.0) / duration;
            
            logger.info("=== TEST COMPLETED ===");
            logger.info("Total Requests: {}", totalRequests);
            logger.info("Successful: {}", successCount.get());
            logger.info("Failed: {}", errorCount.get());
            logger.info("Duration: {} ms", duration);
            logger.info("Throughput: {:.2f} requests/second", requestsPerSecond);
            logger.info("Success Rate: {:.2f}%", (successCount.get() * 100.0) / totalRequests);
            
            connection.disconnect();
            
        } catch (Exception e) {
            logger.error("Test client failed", e);
        }
    }
    
    private static void testGetItem(ServerConnection conn, Random random, int threadId, int reqNum) {
        String itemCode = ITEM_CODES[random.nextInt(ITEM_CODES.length)];
        Request req = new Request(RequestType.GET_ITEM, "getByCode");
        req.addParameter("itemCode", itemCode);
        Response resp = conn.sendRequest(req);
        logger.debug("Thread {} Req {} - GET_ITEM {}: {}", threadId, reqNum, itemCode, resp.getStatus());
    }
    
    private static void testListProducts(ServerConnection conn, int threadId, int reqNum) {
        Request req = new Request(RequestType.PRODUCT_MANAGEMENT, "listProducts");
        Response resp = conn.sendRequest(req);
        logger.debug("Thread {} Req {} - LIST_PRODUCTS: {}", threadId, reqNum, resp.getStatus());
    }
    
    private static void testInventoryQuery(ServerConnection conn, Random random, int threadId, int reqNum) {
        String itemCode = ITEM_CODES[random.nextInt(ITEM_CODES.length)];
        Request req = new Request(RequestType.INVENTORY_MANAGEMENT, "getStockLevel");
        req.addParameter("itemCode", itemCode);
        Response resp = conn.sendRequest(req);
        logger.debug("Thread {} Req {} - GET_STOCK {}: {}", threadId, reqNum, itemCode, resp.getStatus());
    }
    
    private static void testCreateAndCancelBill(ServerConnection conn, Random random, int threadId, int reqNum) {
        try {
            // Create bill
            Request createReq = new Request(RequestType.CREATE_BILL, "create");
            createReq.addParameter("billType", "STORE");
            createReq.addParameter("userId", 1);
            Response createResp = conn.sendRequest(createReq);
            
            if (createResp.getStatus() == ResponseStatus.SUCCESS) {
                logger.debug("Thread {} Req {} - CREATE_BILL: SUCCESS", threadId, reqNum);
            }
        } catch (Exception e) {
            logger.error("Thread {} Req {} - CREATE_BILL failed", threadId, reqNum);
        }
    }
    
    private static void testGetBatchesByItem(ServerConnection conn, Random random, int threadId, int reqNum) {
        String itemCode = ITEM_CODES[random.nextInt(ITEM_CODES.length)];
        Request req = new Request(RequestType.INVENTORY_MANAGEMENT, "getBatchesByItem");
        req.addParameter("itemCode", itemCode);
        Response resp = conn.sendRequest(req);
        logger.debug("Thread {} Req {} - GET_BATCHES {}: {}", threadId, reqNum, itemCode, resp.getStatus());
    }
}
