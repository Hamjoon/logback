package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.mockito.InOrder;

import java.util.concurrent.Executor;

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
 * By providing a concrete subclass that overrides {@code accept(...)} we can
 * inject a mock client and verify that its {@code close()} method is invoked.
 */
public class ConcurrentServerRunner_stop_3_SBTest {

    @Test
    public void testStop() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create mocks for the listener, a client connection and executor
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        ServerListener<Client> mockListener = mock(ServerListener.class);
        Client mockClient = mock(Client.class);
        Executor mockExecutor = mock(Executor.class);

        // --------------------------------------------------------------------
        // Create a concrete runner that overrides the abstract methods.
        // The accept(...) implementation will feed the mock client to the visitor.
        // --------------------------------------------------------------------
        ConcurrentServerRunner<Client> runner = new ConcurrentServerRunner<Client>(mockListener, mockExecutor) {
            @Override
            public void configureClient(Client client) {
                // No configuration needed for this test
            }

            @Override
            public void accept(ClientVisitor<Client> visitor) {
                // The stop() implementation will invoke visitor.visit(...)
                // with the mock client we created above.
                visitor.visit(mockClient);
            }
        };

        // --------------------------------------------------------------------
        // Act – call the method under test
        // --------------------------------------------------------------------
        runner.stop();

        // --------------------------------------------------------------------
        // Assert – verify that both the listener and the client were closed
        // and that the listener is closed before the client.
        // --------------------------------------------------------------------
        InOrder inOrder = inOrder(mockListener, mockClient);
        inOrder.verify(mockListener).close();
        inOrder.verify(mockClient).close();

        // No unexpected interactions
        verifyNoMoreInteractions(mockListener, mockClient);
    }
}
