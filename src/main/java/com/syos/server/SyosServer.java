package com.syos.server;

import com.syos.facade.SyosSystemFacade;
import com.syos.network.*;
import com.syos.util.ApplicationLogger;

import java.io.*;
import java.net.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * SYOS Server Application.
 * Multi-threaded server that handles concurrent client connections.
 * 
 * Clean Architecture: Infrastructure layer
 * - Frameworks & Drivers (Network I/O)
 * 
 * Concurrency Features:
 * - Accepts multiple client connections simultaneously
 * - Each client handled in separate thread
 * - Request queue for processing requests
 * - Thread-safe session management
 */
public class SyosServer {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    
    private final int port;
    private final RequestQueueManager requestQueueManager;
    private final ServerRequestHandler requestHandler;
    private final ConcurrentHashMap<String, ClientSession> sessions;
    private final ExecutorService clientExecutor;
    private ServerSocket serverSocket;
    private volatile boolean running;
    
    // Statistics
    private final AtomicInteger clientCounter = new AtomicInteger(0);
    private final AtomicInteger activeClients = new AtomicInteger(0);
    
    public SyosServer(int port, int threadPoolSize, int maxQueueSize) {
        this.port = port;
        this.requestQueueManager = new RequestQueueManager(threadPoolSize, maxQueueSize);
        this.requestHandler = new ServerRequestHandler(new SyosSystemFacade());
        this.sessions = new ConcurrentHashMap<>();
        this.clientExecutor = Executors.newCachedThreadPool(r -> {
            Thread thread = new Thread(r);
            thread.setName("Client-Handler-" + clientCounter.incrementAndGet());
            thread.setDaemon(true);
            return thread;
        });
        this.running = false;
    }
    
    /**
     * Start the server.
     */
    public void start() throws IOException {
        logger.info("=".repeat(60));
        logger.info("Starting SYOS Server on port {}", port);
        logger.info("=".repeat(60));
        
        serverSocket = new ServerSocket(port);
        serverSocket.setReuseAddress(true);
        running = true;
        
        logger.info("Server started successfully");
        logger.info("Listening for client connections...");
        
        // Accept client connections
        while (running) {
            try {
                Socket clientSocket = serverSocket.accept();
                int clientId = activeClients.incrementAndGet();
                
                logger.info("New client connected: Client-{} from {}",
                        clientId, clientSocket.getInetAddress());
                
                // Handle client in separate thread
                clientExecutor.submit(new ClientHandler(clientSocket, clientId));
                
            } catch (SocketException e) {
                if (running) {
                    logger.error("Socket error accepting client connection", e);
                }
            } catch (IOException e) {
                logger.error("Error accepting client connection", e);
            }
        }
    }
    
    /**
     * Stop the server.
     */
    public void stop() {
        logger.info("Stopping server...");
        running = false;
        
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            logger.error("Error closing server socket", e);
        }
        
        // Close all client sessions
        sessions.values().forEach(ClientSession::close);
        sessions.clear();
        
        // Shutdown executors
        clientExecutor.shutdown();
        requestQueueManager.shutdown();
        
        logger.info("Server stopped. Statistics: {}", requestQueueManager.getStatistics());
    }
    
    /**
     * Get server statistics.
     */
    public String getStatistics() {
        return String.format("Active Clients: %d, %s",
                activeClients.get(), requestQueueManager.getStatistics());
    }
    
    /**
     * Client handler - handles communication with a single client.
     */
    private class ClientHandler implements Runnable {
        private final Socket socket;
        private final int clientId;
        
        ClientHandler(Socket socket, int clientId) {
            this.socket = socket;
            this.clientId = clientId;
        }
        
        @Override
        public void run() {
            String sessionId = "SESSION-" + clientId + "-" + System.currentTimeMillis();
            ClientSession session = new ClientSession(sessionId, socket);
            sessions.put(sessionId, session);
            
            try (ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
                 ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream())) {
                
                out.flush(); // Important: flush the header
                
                logger.info("Client-{} session established: {}", clientId, sessionId);
                
                // Handle requests from this client
                while (running && !socket.isClosed()) {
                    try {
                        Request request = (Request) in.readObject();
                        request.setSessionToken(sessionId);
                        
                        logger.debug("Client-{} sent request: {}", clientId, request);
                        
                        // Submit request to queue for processing
                        Future<Response> futureResponse = requestQueueManager.submitRequest(
                                request, requestHandler);
                        
                        // Wait for response (with timeout)
                        Response response = futureResponse.get(30, TimeUnit.SECONDS);
                        
                        // Send response back to client
                        out.writeObject(response);
                        out.flush();
                        
                        logger.debug("Client-{} received response: {}", clientId, response);
                        
                    } catch (ClassNotFoundException e) {
                        logger.error("Invalid request from Client-{}", clientId, e);
                        break;
                    } catch (TimeoutException e) {
                        logger.error("Request timeout for Client-{}", clientId);
                        Response errorResponse = Response.error("TIMEOUT", "Request timeout");
                        out.writeObject(errorResponse);
                        out.flush();
                    } catch (EOFException e) {
                        logger.info("Client-{} disconnected", clientId);
                        break;
                    } catch (RejectedExecutionException e) {
                        logger.warn("Request rejected for Client-{}: Queue full", clientId);
                        Response errorResponse = Response.error("REJECTED", "Server busy, please try again");
                        out.writeObject(errorResponse);
                        out.flush();
                    }
                }
                
            } catch (IOException e) {
                logger.info("Client-{} connection closed: {}", clientId, e.getMessage());
            } catch (Exception e) {
                logger.error("Error handling Client-" + clientId, e);
            } finally {
                // Clean up
                sessions.remove(sessionId);
                session.close();
                activeClients.decrementAndGet();
                logger.info("Client-{} session ended. Active clients: {}", clientId, activeClients.get());
            }
        }
    }
    
    /**
     * Main method to start the server.
     */
    public static void main(String[] args) {
        int port = 8888;
        int threadPoolSize = 10;
        int maxQueueSize = 100;
        
        if (args.length > 0) {
            port = Integer.parseInt(args[0]);
        }
        if (args.length > 1) {
            threadPoolSize = Integer.parseInt(args[1]);
        }
        if (args.length > 2) {
            maxQueueSize = Integer.parseInt(args[2]);
        }
        
        final SyosServer server = new SyosServer(port, threadPoolSize, maxQueueSize);
        
        // Add shutdown hook
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            logger.info("Shutdown signal received");
            server.stop();
        }));
        
        try {
            server.start();
        } catch (IOException e) {
            logger.error("Failed to start server", e);
            System.exit(1);
        }
    }
    
    /**
     * Client session information.
     */
    private static class ClientSession {
        final String sessionId;
        final Socket socket;
        final long connectedAt;
        volatile boolean authenticated;
        String username;
        
        ClientSession(String sessionId, Socket socket) {
            this.sessionId = sessionId;
            this.socket = socket;
            this.connectedAt = System.currentTimeMillis();
            this.authenticated = false;
        }
        
        void close() {
            try {
                if (socket != null && !socket.isClosed()) {
                    socket.close();
                }
            } catch (IOException e) {
                // Ignore
            }
        }
    }
}
