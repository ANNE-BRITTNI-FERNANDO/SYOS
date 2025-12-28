package com.syos.network;

import com.syos.network.Response;
import com.syos.network.ResponseStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Response Tests")
class ResponseTest {

    @Test
    @DisplayName("Should create success response")
    void testCreateSuccessResponse() {
        // Arrange & Act
        Response response = Response.success("REQ-123");

        // Assert
        assertNotNull(response);
        assertEquals("REQ-123", response.getRequestId());
        assertEquals(ResponseStatus.SUCCESS, response.getStatus());
    }

    @Test
    @DisplayName("Should create error response with message")
    void testCreateErrorResponse() {
        // Arrange & Act
        Response response = Response.error("REQ-123", "Error occurred");

        // Assert
        assertNotNull(response);
        assertEquals("REQ-123", response.getRequestId());
        assertEquals(ResponseStatus.ERROR, response.getStatus());
        assertEquals("Error occurred", response.getMessage());
    }

    @Test
    @DisplayName("Should create error response with error code")
    void testCreateErrorResponseWithCode() {
        // Arrange & Act
        Response response = Response.error("REQ-123", "Not found", "ERR_404");

        // Assert
        assertNotNull(response);
        assertEquals("REQ-123", response.getRequestId());
        assertEquals(ResponseStatus.ERROR, response.getStatus());
        assertEquals("Not found", response.getMessage());
        assertEquals("ERR_404", response.getErrorCode());
    }

    @Test
    @DisplayName("Should add data to response")
    void testAddData() {
        // Arrange
        Response response = Response.success("REQ-123");

        // Act
        response.addData("key1", "value1");
        response.addData("key2", 123);

        // Assert
        Map<String, Object> data = response.getData();
        assertEquals("value1", data.get("key1"));
        assertEquals(123, data.get("key2"));
    }

    @Test
    @DisplayName("Should have timestamp")
    void testTimestamp() {
        // Arrange
        long before = System.currentTimeMillis();

        // Act
        Response response = new Response("REQ-123", ResponseStatus.SUCCESS);
        long after = System.currentTimeMillis();

        // Assert
        assertTrue(response.getTimestamp() >= before);
        assertTrue(response.getTimestamp() <= after);
    }
}
