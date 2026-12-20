package ch.qos.logback.core.net.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link RemoteReceiverServerListener#createClient(String, Socket)}.
 */
public class RemoteReceiverServerListener_createClient_1_SDTest {

    /**
     * Subclass that exposes the protected {@code createClient} method for testing.
     */
    private static class TestListener extends RemoteReceiverServerListener {
        TestListener() {
            // RemoteReceiverServerListener requires a ServerSocket in its constructor.
            // A mock ServerSocket is sufficient for the test.
            super(Mockito.mock(ServerSocket.class));
        }

        RemoteReceiverClient invokeCreateClient(String id, Socket socket) throws IOException {
            return super.createClient(id, socket);
        }
    }

    @Test
    public void testCreateClient_ioExceptionFromSocket() throws Exception {
        // Arrange: mock a Socket that throws IOException when getOutputStream() is called
        Socket mockSocket = Mockito.mock(Socket.class);
        Mockito.doThrow(new IOException("boom")).when(mockSocket).getOutputStream();

        TestListener listener = new TestListener();

        // Act & Assert: the IOException should be propagated by createClient
        try {
            listener.invokeCreateClient("client1", mockSocket);
            fail("Expected IOException to be thrown");
        } catch (IOException e) {
            assertEquals("boom", e.getMessage());
        }
    }
}
