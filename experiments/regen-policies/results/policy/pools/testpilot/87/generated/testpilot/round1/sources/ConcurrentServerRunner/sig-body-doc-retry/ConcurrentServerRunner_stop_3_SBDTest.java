package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.util.concurrent.Executor;

/**
 * Tests the {@code stop()} method of {@link ConcurrentServerRunner}.
 * The test verifies that the internal listener socket is closed and that
 * each client supplied to the {@code accept} callback is also closed.
 */
public class ConcurrentServerRunner_stop_3_SBDTest {

    @Test
    public void testStop() throws Exception {
        // -----------------------------------------------------------------
        // Mocks
        // -----------------------------------------------------------------
        // Mock the ServerSocket that the runner should close.
        ServerSocket mockListener = Mockito.mock(ServerSocket.class);

        // Mock a client that the runner should close.  The Client interface
        // extends {@link java.io.Closeable}, therefore we can verify the
        // {@code close()} call on the mock.
        Client mockClient = Mockito.mock(Client.class);

        // Mock a ServerListener – it is required by the constructor but is
        // not used in this test.
        ServerListener<Client> dummyServerListener = Mockito.mock(ServerListener.class);

        // Simple executor that runs tasks synchronously.
        Executor directExecutor = Runnable::run;

        // -----------------------------------------------------------------
        // Concrete runner implementation
        // -----------------------------------------------------------------
        // The abstract class requires a concrete type that satisfies the
        // generic bound {@code T extends Client}.  We therefore use the
        // {@code Client} type itself.
        ConcurrentServerRunner<Client> runner = new ConcurrentServerRunner<Client>(dummyServerListener,
                                                                                   directExecutor) {

            // The runner creates its own ServerSocket via this method.
            // For the test we return the mocked socket (the actual value is
            // injected later via reflection, but the method must exist).
            @Override
            protected ServerSocket createServerSocket(int port) throws IOException {
                return mockListener;
            }

            // Called for each newly accepted client – not needed for this test.
            @Override
            public void configureClient(Client client) {
                // no‑op
            }

            // The {@code accept} method is defined in {@link ServerRunner}.
            // We make it public (as required by the interface) and simply
            // invoke the visitor with the mocked client.
            @Override
            public void accept(ServerRunner.ClientVisitor<Client> visitor) {
                visitor.visit(mockClient);
            }

            // The runner's main loop – not exercised in this test.
            @Override
            public void run() {
                // no‑op
            }
        };

        // -----------------------------------------------------------------
        // Inject the mocked ServerSocket into the private "listener" field.
        // -----------------------------------------------------------------
        Field listenerField = ConcurrentServerRunner.class.getDeclaredField("listener");
        listenerField.setAccessible(true);
        listenerField.set(runner, mockListener);

        // -----------------------------------------------------------------
        // Execute the method under test.
        // -----------------------------------------------------------------
        runner.stop();

        // -----------------------------------------------------------------
        // Verify interactions.
        // -----------------------------------------------------------------
        // The internal ServerSocket must be closed.
        Mockito.verify(mockListener).close();

        // The client supplied via the accept callback must be closed.
        Mockito.verify(mockClient).close();
    }
}
