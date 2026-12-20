package ch.yoinc.http;

import ch.yoinc.models.InternalUser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ConnectionTest {

    private HttpClient client;
    private HttpResponse<String> response;
    private Connection connection;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() throws Exception {
        client = mock(HttpClient.class);
        response = mock(HttpResponse.class);
        when(client.<String>send(any(HttpRequest.class), any())).thenReturn(response);

        connection = new Connection();
        connection.client = client;
        connection.carthageUrl = "http://carthage.test";
    }

    @AfterEach
    void clearInterrupt() {
        Thread.interrupted();
    }

    private void answer(int status, String body) {
        when(response.statusCode()).thenReturn(status);
        when(response.body()).thenReturn(body);
    }

    private HttpRequest sentRequest() throws Exception {
        ArgumentCaptor<HttpRequest> captor = ArgumentCaptor.forClass(HttpRequest.class);
        verify(client).send(captor.capture(), any());
        return captor.getValue();
    }

    @Test
    void getAllDestinyUsers_postsToCarthageAndParsesTheUsers() throws Exception {
        answer(200, "{\"users\":[{\"userID\":7,\"bungieID\":\"bungie-7\"}]}");

        List<InternalUser> users = connection.getAllDestinyUsers("yb-1");

        assertEquals(1, users.size());
        assertEquals("7", users.getFirst().userID);
        assertEquals("bungie-7", users.getFirst().bungieID);
        HttpRequest request = sentRequest();
        assertEquals("http://carthage.test/bot/destiny/users", request.uri().toString());
        assertEquals("POST", request.method());
    }

    @Test
    void getAllDestinyUsers_returnsEmptyListOnCarthageError() {
        answer(200, "{\"error\":\"Failed to get destiny users\",\"hasError\":true}");

        assertTrue(connection.getAllDestinyUsers("yb-1").isEmpty());
    }

    @Test
    void getAllDestinyUsers_returnsEmptyListOnErrorStatus() {
        answer(500, "Internal Server Error");

        assertTrue(connection.getAllDestinyUsers("yb-1").isEmpty());
    }

    @Test
    void getAllDestinyUsers_returnsEmptyListOnIOException() throws Exception {
        when(client.<String>send(any(HttpRequest.class), any())).thenThrow(new IOException("connection refused"));

        assertTrue(connection.getAllDestinyUsers("yb-1").isEmpty());
    }

    @Test
    void isPowerHigher_postsToCarthageAndParsesTheFlag() throws Exception {
        answer(200, "{\"higher\":true}");

        assertTrue(connection.isPowerHigher("yb-1", "7", 2010, 1));
        assertEquals("http://carthage.test/bot/destiny/light", sentRequest().uri().toString());
    }

    @Test
    void isPowerHigher_falseWhenNotHigher() {
        answer(200, "{\"higher\":false}");

        assertFalse(connection.isPowerHigher("yb-1", "7", 2010, 1));
    }

    @Test
    void isPowerHigher_falseOnCarthageError() {
        answer(200, "{\"error\":\"Failed to check light level\",\"hasError\":true}");

        assertFalse(connection.isPowerHigher("yb-1", "7", 2010, 1));
    }

    @Test
    void isPowerHigher_falseForInvalidUserIDWithoutCallingCarthage() throws Exception {
        assertFalse(connection.isPowerHigher("yb-1", "not-a-number", 2010, 1));
        verify(client, never()).send(any(HttpRequest.class), any());
    }

    @Test
    void isPowerHigher_keepsTheInterruptFlag() throws Exception {
        when(client.<String>send(any(HttpRequest.class), any())).thenThrow(new InterruptedException("interrupted"));

        assertFalse(connection.isPowerHigher("yb-1", "7", 2010, 1));
        assertTrue(Thread.currentThread().isInterrupted());
    }
}
