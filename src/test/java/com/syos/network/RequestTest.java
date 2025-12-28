package com.syos.network;

import com.syos.network.Request;
import com.syos.network.RequestType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Request Tests")
class RequestTest {

    @Test
    @DisplayName("Should create request with type and action")
    void testCreateRequest() {
        // Arrange & Act
        Request request = new Request(RequestType.GET_ITEM, "GET_ITEM");

        // Assert
        assertNotNull(request);
        assertEquals(RequestType.GET_ITEM, request.getType());
        assertEquals("GET_ITEM", request.getAction());
        assertNotNull(request.getRequestId());
    }

    @Test
    @DisplayName("Should generate unique request IDs")
    void testUniqueRequestIds() throws InterruptedException {
        // Arrange & Act
        Request request1 = new Request(RequestType.LOGIN, "ACTION1");
        Thread.sleep(1); // Ensure different timestamp
        Request request2 = new Request(RequestType.LOGOUT, "ACTION2");

        // Assert
        assertNotEquals(request1.getRequestId(), request2.getRequestId());
    }

    @Test
    @DisplayName("Should add and get parameters")
    void testAddParameter() {
        // Arrange
        Request request = new Request(RequestType.GET_ITEM, "GET_ITEM");

        // Act
        request.addParameter("itemCode", "ITEM-001");
        request.addParameter("quantity", 5);

        // Assert
        assertEquals("ITEM-001", request.getParameter("itemCode"));
        assertEquals(5, request.getParameter("quantity"));
    }

    @Test
    @DisplayName("Should set and get session token")
    void testSessionToken() {
        // Arrange
        Request request = new Request(RequestType.PING, "GET_ITEM");

        // Act
        request.setSessionToken("TOKEN-123");

        // Assert
        assertEquals("TOKEN-123", request.getSessionToken());
    }

    @Test
    @DisplayName("Should have timestamp")
    void testTimestamp() {
        // Arrange & Act
        long before = System.currentTimeMillis();
        Request request = new Request(RequestType.PING, "PING");
        long after = System.currentTimeMillis();

        // Assert
        assertTrue(request.getTimestamp() >= before);
        assertTrue(request.getTimestamp() <= after);
    }
}
