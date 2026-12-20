package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import ch.qos.logback.core.net.server.ClientVisitor;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * Tests for {@link ConcurrentServerRunner#accept(ClientVisitor)}.
 */
public class ConcurrentServerRunner_accept_4_SDTest {

    @Test
    public void testAccept() throws Exception {
        // Mock the low‑level networking objects
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        Socket mockSocket = Mockito.mock(Socket.class);
        Mockito.when(mockServerSocket.accept()).thenReturn(mockSocket);

        // Mock a visitor that will be called with the accepted socket
        @SuppressWarnings("unchecked")
        ClientVisitor<String> mockVisitor = (ClientVisitor<String>) Mockito.mock(ClientVisitor.class);
        Mockito.when(mockVisitor.visit(mockSocket)).thenReturn("visitor‑result");

        // Create the runner – the constructor that accepts a ServerSocket exists in Logback
        ConcurrentServerRunner<String> runner = new ConcurrentServerRunner<>(mockServerSocket);

        // Invoke the method under test
        String result = runner.accept(mockVisitor);

        // Verify the result and interactions
        assertNotNull("Result must not be null", result);
        assertEquals("visitor‑result", result);
        Mockito.verify(mockServerSocket).accept();
        Mockito.verify(mockVisitor).visit(mockSocket);
    }
}
