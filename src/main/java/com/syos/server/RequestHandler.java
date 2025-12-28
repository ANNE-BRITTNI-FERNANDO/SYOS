package com.syos.server;

import com.syos.network.Request;
import com.syos.network.Response;

/**
 * Interface for handling requests.
 * 
 * Clean Architecture: Application Business Rules layer
 * - Defines the contract for request processing
 */
@FunctionalInterface
public interface RequestHandler {
    /**
     * Handle a request and return a response.
     * 
     * @param request the request to handle
     * @return the response
     */
    Response handle(Request request);
}
