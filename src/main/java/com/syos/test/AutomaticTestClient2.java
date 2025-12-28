package com.syos.test;

import com.syos.client.ServerConnection;
import com.syos.network.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Random;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Automatic Test Client 2 - Simulates different concurrent user scenarios.
 * Focuses on database operations and transaction-heavy requests.
 */
public class AutomaticTestClient2 {
    
    private static final Logger logger = LoggerFactory.getLogger("TEST_CLIENT_2");
    private static final int NUM_THREADS = 15;
    private static final int REQUESTS_PER_THREAD = 40;
    
    private static AtomicInteger successCount = new AtomicInteger(0);
    private static AtomicInteger errorCount = new AtomicInteger(0);
    
    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "localhost";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 8889;
        
        logger.info("=== AUTOMATIC TEST CLIENT 2 STARTED ===");
        logger.info("Connecting to server: {}:{}", host, port);
        logger.info("Configuration: {} threads, {} requests per thread = {} total requests",
                NUM_THREADS, REQUESTS_PER_THREAD, NUM_THREADS * REQUESTS_PER_THREAD);
        
        try {
            ServerConnection connection = new ServerConnection(host, port);
            logger.info("Connected to server successfully");
            
            // Login
            Request loginReq = new Request(RequestType.LOGIN, "authenticate");
            loginReq.addParameter("username", "cashier1");
            loginReq.addParameter("password", "cashier123");
            Response loginResp = connection.sendRequest(loginReq);
            
            if (loginResp.getStatus() != ResponseStatus.SUCCESS) {
                logger.error("Login failed: {}", loginResp.getMessage());
                return;
            }
            
            logger.info("Login successful");
            
            ExecutorService executor = Executors.newFixedThreadPool(NUM_THREADS);
            CountDownLatch latch = new CountDownLatch(NUM_THREADS * REQUESTS_PER_THREAD);
            long startTime = System.currentTimeMillis();
            
            logger.info("Starting concurrent request storm...");
            
            // Submit tasks with delays to simulate real users
            for (int t = 0; t < NUM_THREADS; t++) {
                final int threadId = t;
                executor.submit(() -> {
                    Random random = new Random();
                    for (int i = 0; i < REQUESTS_PER_THREAD; i++) {
                        try {
                            // Add small random delay to simulate realistic usage
                            Thread.sleep(random.nextInt(10));
                            
                            switch (i % 4) {
                                case 0:
                                    testUserManagement(connection, threadId, i);
                                    break;
                                case 1:
                                    testCategoryOperations(connection, threadId, i);
                                    break;
                                case 2:
                                    testCustomerOperations(connection, threadId, i);
                                    break;
                                case 3:
                                    testReportGeneration(connection, threadId, i);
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
            
            // Wait for completion
            latch.await();
            long endTime = System.currentTimeMillis();
            
            executor.shutdown();
            executor.awaitTermination(5, TimeUnit.SECONDS);
            
            // Statistics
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
    
    private static void testUserManagement(ServerConnection conn, int threadId, int reqNum) {
        Request req = new Request(RequestType.USER_MANAGEMENT, "listUsers");
        Response resp = conn.sendRequest(req);
        logger.debug("Thread {} Req {} - LIST_USERS: {}", threadId, reqNum, resp.getStatus());
    }
    
    private static void testCategoryOperations(ServerConnection conn, int threadId, int reqNum) {
        Request req = new Request(RequestType.PRODUCT_MANAGEMENT, "listCategories");
        Response resp = conn.sendRequest(req);
        logger.debug("Thread {} Req {} - LIST_CATEGORIES: {}", threadId, reqNum, resp.getStatus());
    }
    
    private static void testCustomerOperations(ServerConnection conn, int threadId, int reqNum) {
        Request req = new Request(RequestType.CUSTOMER_MANAGEMENT, "searchCustomers");
        req.addParameter("searchTerm", "");
        Response resp = conn.sendRequest(req);
        logger.debug("Thread {} Req {} - SEARCH_CUSTOMERS: {}", threadId, reqNum, resp.getStatus());
    }
    
    private static void testReportGeneration(ServerConnection conn, int threadId, int reqNum) {
        Request req = new Request(RequestType.REPORTS, "getInventorySummary");
        Response resp = conn.sendRequest(req);
        logger.debug("Thread {} Req {} - INVENTORY_REPORT: {}", threadId, reqNum, resp.getStatus());
    }
}
