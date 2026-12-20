package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the {@link ConcurrentServerRunner#accept(ClientVisitor)} method.
 */
public class ConcurrentServerRunner_accept_4_SDTest {

    /**
     * Minimal {@link Client} implementation used only for type‑safety in the test.
     */
    private static class DummyClient implements Client {
        @Override
        public void run() {
            // no‑op
        }
    }

    @Test
    public void testAccept() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock a ServerSocket that will return a mock Socket once and then throw
        // an IOException to break the accept‑loop.
        ServerSocket mockServerSocket = mock(ServerSocket.class);
        Socket mockSocket = mock(Socket.class);

        // first call returns a socket, second call throws to stop the loop
        when(mockServerSocket.accept())
                .thenReturn(mockSocket)               // first client
                .thenThrow(new IOException("stop")); // break loop

        // Mock a ClientVisitor – we only need to verify that its visit method is
        // invoked with the socket returned by the mocked ServerSocket.
        @SuppressWarnings("unchecked")
        ClientVisitor<DummyClient> mockVisitor = mock(ClientVisitor.class);
        DummyClient dummyClient = new DummyClient();

        // make visit return a dummy client (any non‑null value is fine)
        when(mockVisitor.visit(mockSocket)).thenReturn(dummyClient);

        // Create a concrete runner (ConcurrentServerRunner is abstract) using an
        // anonymous subclass that provides a dummy implementation of the abstract
        // createClient method – it will never be called because we use the visitor.
        ConcurrentServerRunner<DummyClient> runner =
                new ConcurrentServerRunner<DummyClient>(mockServerSocket, new ContextAwareBase()) {
                    @Override
                    protected DummyClient createClient(Socket socket) {
                        // Not used in this test
                        return null;
                    }
                };

        // ----- act -----------------------------------------------------------
        // Run accept() in a separate thread because it blocks waiting for
        // connections.
        Thread acceptThread = new Thread(() -> runner.accept(mockVisitor));
        acceptThread.start();

        // Give the thread a moment to execute the accept logic.
        acceptThread.join(500); // wait up to 500 ms

        // ----- assert --------------------------------------------------------
        // Verify that the visitor's visit method was called exactly once with the
        // mock socket.
        verify(mockVisitor, times(1)).visit(mockSocket);
        // Verify that the server socket's accept method was called at least twice
        // (once to get the client, once to trigger the IOException and exit).
        verify(mockServerSocket, atLeast(2)).accept();

        // Ensure the accept thread has terminated.
        assertFalse("accept thread should have finished", acceptThread.isAlive());
    }
}
