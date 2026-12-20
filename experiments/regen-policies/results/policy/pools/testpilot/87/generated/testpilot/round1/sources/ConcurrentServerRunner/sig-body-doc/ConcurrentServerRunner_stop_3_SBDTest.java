package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import ch.qos.logback.core.net.server.ConcurrentServerRunner.ClientVisitor;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.Closeable;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;

/**
 * Tests the {@code stop()} method of {@link ConcurrentServerRunner}.
 * The test verifies that the internal listener socket is closed and that
 * each client supplied to the {@code accept} callback is also closed.
 */
public class ConcurrentServerRunner_stop_3_SBDTest {

    @Test
    public void testStop() throws Exception {
        // Mock the ServerSocket that the runner should close.
        ServerSocket mockListener = Mockito.mock(ServerSocket.class);

        // Mock a client that the runner should close.
        Closeable mockClient = Mockito.mock(Closeable.class);

        // Create a concrete instance of the abstract ConcurrentServerRunner.
        // The abstract methods are implemented minimally for the purpose of the test.
        ConcurrentServerRunner<Object> runner = new ConcurrentServerRunner<Object>() {
            @Override
            protected ServerSocket createServerSocket(int port) throws IOException {
                // Not used in this test – the listener is injected via reflection.
                return mockListener;
            }

            @Override
            protected void accept(ClientVisitor<Object> visitor) {
                // Simulate the iteration over registered clients.
                visitor.visit(mockClient);
            }

            @Override
            public void run() {
                // No‑op – not needed for this test.
            }
        };

        // Inject the mocked listener into the private field of the runner.
        Field listenerField = ConcurrentServerRunner.class.getDeclaredField("listener");
        listenerField.setAccessible(true);
        listenerField.set(runner, mockListener);

        // Invoke the method under test.
        runner.stop();

        // Verify that the listener socket was closed.
        Mockito.verify(mockListener).close();

        // Verify that the client supplied via the accept callback was closed.
        Mockito.verify(mockClient).close();
    }
}
