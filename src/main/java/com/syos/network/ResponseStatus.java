package com.syos.network;

/**
 * Status of a response from the server.
 * 
 * Clean Architecture: Part of Interface Adapters layer
 */
public enum ResponseStatus {
    SUCCESS,
    ERROR,
    UNAUTHORIZED,
    NOT_FOUND,
    VALIDATION_ERROR,
    SERVER_ERROR
}
