package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Test for {@link ServerSocketListener#acceptClient()}.
 */
public class ServerSocketListener_acceptClient_1_STest {

    /**
     * Minimal {@link Client} implementation used only for the test.
     */
    private static class DummyClient implements Client {
        @Override public void run() { /* no‑op */ }
        @Override public void stop() { /* no‑op */ }
    }

    /**
     * Concrete {@link ServerSocketListener} that returns a {@link DummyClient}
     * and checks that the socket supplied to {@code createClient} is the mocked one.
     */
    private static class TestListener extends ServerSocketListener<DummyClient> {

        private final Socket expectedSocket;

        TestListener(ServerSocket serverSocket, Socket expectedSocket) {
            super(serverSocket);               // use the protected constructor
            this.expectedSocket = expectedSocket;
        }

        /**
         * The signature of the abstract method in {@link ServerSocketListener}
         * is {@code createClient(String remoteHost, Socket socket)}.
         */
        @Override
        protected DummyClient createClient(String remoteHost, Socket socket) {
            // Verify that the socket passed to createClient is the mocked one
            assertSame("Socket passed to createClient should be the mocked one",
                       expectedSocket, socket);
            // The remote host is not relevant for this test, but we could check it if we wanted.
            return new DummyClient();
        }
    }

    @Test
    public void testAcceptClient() throws IOException {
        // Mock the low‑level networking objects
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        Socket mockSocket = Mockito.mock(Socket.class);
        Mockito.when(mockServerSocket.accept()).thenReturn(mockSocket);

        // Create the listener under test
        TestListener listener = new TestListener(mockServerSocket, mockSocket);

        // Invoke the method under test
        DummyClient client = listener.acceptClient();

        // Verify the returned value is a non‑null DummyClient instance
        assertNotNull("acceptClient should return a client instance", client);
        assertTrue("Returned client should be of type DummyClient", client instanceof DummyClient);

        // Ensure that ServerSocket.accept() was invoked exactly once
        Mockito.verify(mockServerSocket, Mockito.times(1)).accept();
    }
}
