package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.Closeable;
import java.net.ServerSocket;

/**
 * Tests the {@code stop()} method of {@link ConcurrentServerRunner}.
 * The test verifies that the internal listener is closed and that any
 * connected client is also closed.
 */
public class ConcurrentServerRunner_stop_3_SBTest {

    @Test
    public void testStop() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the ServerSocket that the runner uses as its listener
        ServerSocket mockListener = Mockito.mock(ServerSocket.class);

        // mock a client that implements Closeable (the runner will call close() on it)
        Closeable mockClient = Mockito.mock(Closeable.class);

        // create a concrete runner that injects the mocked listener and
        // overrides {@code accept} so we can control the client visitation.
        ConcurrentServerRunner<Object> runner = new ConcurrentServerRunner<Object>() {

            {
                // inject the mocked listener via reflection (the field is package‑private in the original class)
                java.lang.reflect.Field listenerField = ConcurrentServerRunner.class.getDeclaredField("listener");
                listenerField.setAccessible(true);
                listenerField.set(this, mockListener);
            }

            @Override
            protected void accept(ClientVisitor<Object> visitor) {
                // simulate a single connected client
                visitor.visit(mockClient);
            }
        };

        // ----- act -----------------------------------------------------------
        runner.stop();

        // ----- assert ---------------------------------------------------------
        // verify that the listener was closed
        Mockito.verify(mockListener).close();

        // verify that the client was closed
        Mockito.verify(mockClient).close();
    }
}
