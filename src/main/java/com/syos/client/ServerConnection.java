package com.syos.client;

import com.syos.network.Request;
import com.syos.network.Response;
import com.syos.network.ResponseStatus;
import com.syos.util.ApplicationLogger;

import java.io.*;
import java.net.Socket;
import java.net.SocketException;

/**
 * Client-side connection manager for SYOS Server.
 * Handles socket communication with the server using pure Java.
 * 
 * Clean Architecture: Interface Adapters layer
 * - Adapts network protocol to client needs
 * 
 * Features:
 * - Persistent connection to server
 * - Request/Response serialization
 * - Connection error handling
 * - Thread-safe operations
 */
public class ServerConnection {
    
    private static final ApplicationLogger logger = ApplicationLogger.getInstance();
    
    private final String host;
    private final int port;
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private boolean connected;
    private String sessionToken;
    
    public ServerConnection(String host, int port) {
        this.host = host;
        this.port = port;
        this.connected = false;
    }
    
    /**
     * Connect to the server.
     */
    public synchronized boolean connect() {
        try {
            logger.info("Connecting to server at {}:{}...", host, port);
            
            socket = new Socket(host, port);
            
            // Create output stream first (required for ObjectStreams)
            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            
            // Then create input stream
            in = new ObjectInputStream(socket.getInputStream());
            
            connected = true;
            logger.info("Connected to server successfully");
            
            return true;
            
        } catch (IOException e) {
            logger.error("Failed to connect to server: {}", e.getMessage());
            connected = false;
            return false;
        }
    }
    
    /**
     * Send a request to the server and wait for response.
     * Thread-safe method for synchronous request/response.
     */
    public synchronized Response sendRequest(Request request) {
        if (!connected) {
            logger.error("Not connected to server");
            return Response.error(request.getRequestId(), "Not connected to server");
        }
        
        try {
            // Add session token if available
            if (sessionToken != null && request.getSessionToken() == null) {
                request.setSessionToken(sessionToken);
            }
            
            logger.debug("Sending request: {} - {}", request.getType(), request.getAction());
            
            // Send request
            out.writeObject(request);
            out.flush();
            out.reset(); // Clear object cache to prevent memory leaks
            
            // Wait for response
            Response response = (Response) in.readObject();
            
            logger.debug("Received response: {} - {}", 
                    response.getStatus(), response.getMessage());
            
            return response;
            
        } catch (SocketException e) {
            logger.error("Connection lost: {}", e.getMessage());
            connected = false;
            return Response.error(request.getRequestId(), "Connection lost");
            
        } catch (IOException e) {
            logger.error("I/O error sending request: {}", e.getMessage());
            return Response.error(request.getRequestId(), "Communication error: " + e.getMessage());
            
        } catch (ClassNotFoundException e) {
            logger.error("Invalid response from server: {}", e.getMessage());
            return Response.error(request.getRequestId(), "Invalid server response");
        }
    }
    
    /**
     * Set the session token for authentication.
     */
    public void setSessionToken(String sessionToken) {
        this.sessionToken = sessionToken;
        logger.debug("Session token updated");
    }
    
    /**
     * Get the current session token.
     */
    public String getSessionToken() {
        return sessionToken;
    }
    
    /**
     * Check if connected to server.
     */
    public boolean isConnected() {
        return connected && socket != null && !socket.isClosed();
    }
    
    /**
     * Disconnect from server.
     */
    public synchronized void disconnect() {
        logger.info("Disconnecting from server...");
        
        try {
            if (out != null) {
                out.close();
            }
        } catch (IOException e) {
            logger.error("Error closing output stream", e);
        }
        
        try {
            if (in != null) {
                in.close();
            }
        } catch (IOException e) {
            logger.error("Error closing input stream", e);
        }
        
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            logger.error("Error closing socket", e);
        }
        
        connected = false;
        sessionToken = null;
        logger.info("Disconnected from server");
    }
    
    /**
     * Get connection info.
     */
    public String getConnectionInfo() {
        return String.format("%s:%d [%s]", host, port, 
                connected ? "Connected" : "Disconnected");
    }
}
