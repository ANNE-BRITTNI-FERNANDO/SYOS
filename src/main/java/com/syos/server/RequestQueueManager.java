package com.syos.server;

import com.syos.network.Request;
import com.syos.network.Response;
import com.syos.util.ApplicationLogger;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Request Queue Manager for handling concurrent requests.
 * Implements a thread-safe queue with worker threads.
 * 
 * Clean Architecture: Infrastructure layer
 * - Manages concurrency for application
 * 
 * Concurrency Features:
 * - BlockingQueue for thread-safe request queuing
 * - ThreadPoolExecutor for worker thread management
 * - Future-based asynchronous processing
 */
public class RequestQueueManager {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    
    private final BlockingQueue<QueuedRequest> requestQueue;
    private final ExecutorService executorService;
    private final int maxQueueSize;
    private final int threadPoolSize;
    private volatile boolean running;
    
    // Statistics
    private final AtomicInteger processedRequests = new AtomicInteger(0);
    private final AtomicInteger queuedRequests = new AtomicInteger(0);
    private final AtomicInteger rejectedRequests = new AtomicInteger(0);
    
    public RequestQueueManager(int threadPoolSize, int maxQueueSize) {
        this.threadPoolSize = threadPoolSize;
        this.maxQueueSize = maxQueueSize;
        this.requestQueue = new LinkedBlockingQueue<>(maxQueueSize);
        this.executorService = new ThreadPoolExecutor(
                threadPoolSize / 2,  // Core pool size
                threadPoolSize,       // Max pool size
                60L,                  // Keep alive time
                TimeUnit.SECONDS,
                new LinkedBlockingQueue<>(),
                new ThreadFactory() {
                    private final AtomicInteger threadNumber = new AtomicInteger(1);
                    
                    @Override
                    public Thread newThread(Runnable r) {
                        Thread thread = new Thread(r, "SYOS-Worker-" + threadNumber.getAndIncrement());
                        thread.setDaemon(false);
                        return thread;
                    }
                }
        );
        this.running = true;
        
        logger.info("RequestQueueManager initialized with {} threads and queue size {}",
                threadPoolSize, maxQueueSize);
    }
    
    /**
     * Submit a request for processing.
     * Returns a Future that will contain the response.
     * 
     * @param request the request to process
     * @param handler the handler to process the request
     * @return Future containing the response
     * @throws RejectedExecutionException if queue is full
     */
    public Future<Response> submitRequest(Request request, RequestHandler handler) {
        if (!running) {
            throw new IllegalStateException("RequestQueueManager is not running");
        }
        
        CompletableFuture<Response> future = new CompletableFuture<>();
        QueuedRequest queuedRequest = new QueuedRequest(request, handler, future);
        
        boolean added = requestQueue.offer(queuedRequest);
        
        if (!added) {
            rejectedRequests.incrementAndGet();
            logger.warn("Request queue full! Rejected request: {}", request.getRequestId());
            throw new RejectedExecutionException("Request queue is full");
        }
        
        queuedRequests.incrementAndGet();
        logger.debug("Request queued: {} (Queue size: {})", request.getRequestId(), requestQueue.size());
        
        // Submit task to process the request
        executorService.submit(() -> processQueuedRequest(queuedRequest));
        
        return future;
    }
    
    /**
     * Process a queued request.
     */
    private void processQueuedRequest(QueuedRequest queuedRequest) {
        try {
            logger.debug("Processing request: {}", queuedRequest.request.getRequestId());
            
            Response response = queuedRequest.handler.handle(queuedRequest.request);
            queuedRequest.future.complete(response);
            
            processedRequests.incrementAndGet();
            queuedRequests.decrementAndGet();
            
            logger.debug("Request processed: {} (Status: {})",
                    queuedRequest.request.getRequestId(), response.getStatus());
            
        } catch (Exception e) {
            logger.error("Error processing request: " + queuedRequest.request.getRequestId(), e);
            
            Response errorResponse = Response.error(
                    queuedRequest.request.getRequestId(),
                    "Server error: " + e.getMessage(),
                    "SERVER_ERROR"
            );
            queuedRequest.future.complete(errorResponse);
            
            queuedRequests.decrementAndGet();
        }
    }
    
    /**
     * Get queue statistics.
     */
    public QueueStatistics getStatistics() {
        return new QueueStatistics(
                processedRequests.get(),
                queuedRequests.get(),
                rejectedRequests.get(),
                requestQueue.size(),
                maxQueueSize
        );
    }
    
    /**
     * Shutdown the queue manager.
     */
    public void shutdown() {
        logger.info("Shutting down RequestQueueManager...");
        running = false;
        
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(30, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
        
        logger.info("RequestQueueManager shutdown complete. Processed: {}, Rejected: {}",
                processedRequests.get(), rejectedRequests.get());
    }
    
    /**
     * Inner class representing a queued request.
     */
    private static class QueuedRequest {
        final Request request;
        final RequestHandler handler;
        final CompletableFuture<Response> future;
        
        QueuedRequest(Request request, RequestHandler handler, CompletableFuture<Response> future) {
            this.request = request;
            this.handler = handler;
            this.future = future;
        }
    }
    
    /**
     * Statistics for the request queue.
     */
    public static class QueueStatistics {
        public final int processedRequests;
        public final int queuedRequests;
        public final int rejectedRequests;
        public final int currentQueueSize;
        public final int maxQueueSize;
        
        QueueStatistics(int processed, int queued, int rejected, int current, int max) {
            this.processedRequests = processed;
            this.queuedRequests = queued;
            this.rejectedRequests = rejected;
            this.currentQueueSize = current;
            this.maxQueueSize = max;
        }
        
        @Override
        public String toString() {
            return String.format("QueueStats[processed=%d, queued=%d, rejected=%d, current=%d/%d]",
                    processedRequests, queuedRequests, rejectedRequests, currentQueueSize, maxQueueSize);
        }
    }
}
