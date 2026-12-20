package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.mockito.Mockito;

import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;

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

        // Mock a Client that will be created from the socket
        @SuppressWarnings("unchecked")
        Client mockClient = Mockito.mock(Client.class);

        // Mock a visitor that will be called with the created client
        @SuppressWarnings("unchecked")
        ClientVisitor<Client> mockVisitor = (ClientVisitor<Client>) Mockito.mock(ClientVisitor.class);
        Mockito.when(mockVisitor.visit(mockClient)).thenReturn(mockClient);

        // Create a concrete runner – we subclass the abstract class just for the test
        ConcurrentServerRunner<Client> runner = new ConcurrentServerRunner<Client>(mockServerSocket) {
            @Override
            protected Client createClient(Socket socket) {
                // In the real implementation a Client would be built from the socket.
                // For the test we simply return the mocked client.
                return mockClient;
            }
        };

        // Invoke the method under test
        Client result = runner.accept(mockVisitor);

        // Verify the result and interactions
        assertNotNull("Result must not be null", result);
        assertSame("The visitor should return the same client instance", mockClient, result);
        Mockito.verify(mockServerSocket).accept();
        Mockito.verify(mockVisitor).visit(mockClient);
    }
}
