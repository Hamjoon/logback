package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.Closeable;
import java.io.IOException;
import java.lang.reflect.Field;

/**
 * Tests the {@link ConcurrentServerRunner#stop()} method.
 *
 * The test verifies that:
 * <ul>
 *   <li>The listener's {@code close()} method is invoked.</li>
 *   <li>All accepted client connections are closed.</li>
 * </ul>
 *
 * The test uses a concrete anonymous subclass of {@code ConcurrentServerRunner}
 * that overrides {@code accept(ClientVisitor)} to feed a mocked client to the
 * visitor. The internal {@code listener} field is injected via reflection.
 */
public class ConcurrentServerRunner_stop_3_SBTest {

    @Test
    public void testStop() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create mocks for the listener and a client connection.
        // --------------------------------------------------------------------
        Closeable mockListener = Mockito.mock(Closeable.class);
        Closeable mockClient   = Mockito.mock(Closeable.class);

        // --------------------------------------------------------------------
        // Create a concrete runner that overrides the abstract accept method.
        // The overridden method simply hands the mocked client to the visitor.
        // --------------------------------------------------------------------
        ConcurrentServerRunner runner = new ConcurrentServerRunner() {
            @Override
            protected void accept(ClientVisitor<Object> visitor) {
                // Simulate one client being present.
                visitor.visit(mockClient);
            }
        };

        // --------------------------------------------------------------------
        // Inject the mocked listener into the private 'listener' field.
        // --------------------------------------------------------------------
        Field listenerField = ConcurrentServerRunner.class.getDeclaredField("listener");
        listenerField.setAccessible(true);
        listenerField.set(runner, mockListener);

        // --------------------------------------------------------------------
        // Act – invoke the method under test.
        // --------------------------------------------------------------------
        runner.stop();

        // --------------------------------------------------------------------
        // Assert – verify that both the listener and the client were closed.
        // --------------------------------------------------------------------
        Mockito.verify(mockListener).close();
        Mockito.verify(mockClient).close();
    }
}
