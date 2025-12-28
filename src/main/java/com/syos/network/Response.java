package com.syos.network;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * Response object for client-server communication.
 * Represents a response sent from server to client.
 * 
 * Clean Architecture: Part of Interface Adapters layer
 */
public class Response implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String requestId;
    private ResponseStatus status;
    private String message;
    private Map<String, Object> data;
    private String errorCode;
    private long timestamp;
    
    public Response() {
        this.data = new HashMap<>();
        this.timestamp = System.currentTimeMillis();
    }
    
    public Response(String requestId, ResponseStatus status) {
        this();
        this.requestId = requestId;
        this.status = status;
    }
    
    public static Response success(String requestId) {
        return new Response(requestId, ResponseStatus.SUCCESS);
    }
    
    public static Response error(String requestId, String message) {
        Response response = new Response(requestId, ResponseStatus.ERROR);
        response.setMessage(message);
        return response;
    }
    
    public static Response error(String requestId, String message, String errorCode) {
        Response response = error(requestId, message);
        response.setErrorCode(errorCode);
        return response;
    }
    
    // Getters and setters
    public String getRequestId() {
        return requestId;
    }
    
    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }
    
    public ResponseStatus getStatus() {
        return status;
    }
    
    public void setStatus(ResponseStatus status) {
        this.status = status;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public Map<String, Object> getData() {
        return data;
    }
    
    public void setData(Map<String, Object> data) {
        this.data = data;
    }
    
    public void addData(String key, Object value) {
        this.data.put(key, value);
    }
    
    public Object getData(String key) {
        return data.get(key);
    }
    
    public String getErrorCode() {
        return errorCode;
    }
    
    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }
    
    public long getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
    
    public boolean isSuccess() {
        return status == ResponseStatus.SUCCESS;
    }
    
    @Override
    public String toString() {
        return String.format("Response[id=%s, status=%s, message=%s]",
                requestId, status, message);
    }
}
