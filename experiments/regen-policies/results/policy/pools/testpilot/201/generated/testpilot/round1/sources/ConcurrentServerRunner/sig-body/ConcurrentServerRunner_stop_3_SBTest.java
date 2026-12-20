package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.io.Closeable;
import java.io.IOException;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the {@link ConcurrentServerRunner#stop()} method.
 *
 * The test verifies that:
 * <ul>
 *   <li>The server socket (listener) is closed.</li>
 *   <li>All accepted client connections are closed.</li>
 * </ul>
 *
 * The implementation of {@code stop()} in the source code is:
 *
 * <pre>
 * public void stop() throws IOException {
 *     listener.close();
 *     accept(new ClientVisitor<T>() {
 *         public void visit(T client) {
 *             client.close();
 *         }
 *     });
 * }
 * </pre>
 *
 * By providing a concrete subclass that overrides {@code accept(...)} we can
 * inject a mock client and verify that its {@code close()} method is invoked.
 */
public class ConcurrentServerRunner_stop_3_SBTest {

    @Test
    public void testStop() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create mocks for the listener and a client connection
        // --------------------------------------------------------------------
        Closeable mockListener = mock(Closeable.class);
        Closeable mockClient   = mock(Closeable.class);

        // --------------------------------------------------------------------
        // Create a concrete runner that overrides accept(...) so we can
        // supply the mock client to the visitor.
        // --------------------------------------------------------------------
        ConcurrentServerRunner<Object> runner = new ConcurrentServerRunner<Object>() {
            @Override
            protected void accept(ClientVisitor<Object> visitor) {
                // The stop() implementation will invoke visitor.visit(...)
                // with the mock client we created above.
                visitor.visit(mockClient);
            }
        };

        // --------------------------------------------------------------------
        // Inject the mock listener into the runner via reflection.
        // The field name in the original source is "listener".
        // --------------------------------------------------------------------
        Field listenerField = ConcurrentServerRunner.class.getDeclaredField("listener");
        listenerField.setAccessible(true);
        listenerField.set(runner, mockListener);

        // --------------------------------------------------------------------
        // Act – call the method under test
        // --------------------------------------------------------------------
        runner.stop();

        // --------------------------------------------------------------------
        // Assert – verify that both the listener and the client were closed.
        // Also verify the order: listener first, then client.
        // --------------------------------------------------------------------
        InOrder inOrder = inOrder(mockListener, mockClient);
        inOrder.verify(mockListener).close();
        inOrder.verify(mockClient).close();

        // No unexpected interactions
        verifyNoMoreInteractions(mockListener, mockClient);
    }
}
