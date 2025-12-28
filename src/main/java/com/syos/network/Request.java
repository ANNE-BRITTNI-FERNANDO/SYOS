package com.syos.network;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * Request object for client-server communication.
 * Represents a request sent from client to server.
 * 
 * Clean Architecture: Part of Interface Adapters layer
 * - Converts between network format and application use cases
 */
public class Request implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String requestId;
    private RequestType type;
    private String action;
    private Map<String, Object> parameters;
    private String sessionToken;
    private long timestamp;
    
    public Request() {
        this.parameters = new HashMap<>();
        this.timestamp = System.currentTimeMillis();
    }
    
    public Request(RequestType type, String action) {
        this();
        this.type = type;
        this.action = action;
        this.requestId = generateRequestId();
    }
    
    private String generateRequestId() {
        return "REQ-" + System.currentTimeMillis() + "-" + Thread.currentThread().getId();
    }
    
    // Getters and setters
    public String getRequestId() {
        return requestId;
    }
    
    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }
    
    public RequestType getType() {
        return type;
    }
    
    public void setType(RequestType type) {
        this.type = type;
    }
    
    public String getAction() {
        return action;
    }
    
    public void setAction(String action) {
        this.action = action;
    }
    
    public Map<String, Object> getParameters() {
        return parameters;
    }
    
    public void setParameters(Map<String, Object> parameters) {
        this.parameters = parameters;
    }
    
    public void addParameter(String key, Object value) {
        this.parameters.put(key, value);
    }
    
    public Object getParameter(String key) {
        return parameters.get(key);
    }
    
    public String getSessionToken() {
        return sessionToken;
    }
    
    public void setSessionToken(String sessionToken) {
        this.sessionToken = sessionToken;
    }
    
    public long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
    
    @Override
    public String toString() {
        return String.format("Request[id=%s, type=%s, action=%s, params=%d]",
                requestId, type, action, parameters.size());
    }
}
