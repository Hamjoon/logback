package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.concurrent.Executor;

/**
 * Tests the protected {@code configureClient(RemoteReceiverClient)} method of
 * {@link RemoteReceiverServerRunner}. The test creates a concrete subclass that
 * exposes the protected method as {@code publicConfigureClient} and verifies
 * that the method returns {@code true} when a well‑behaved {@link RemoteReceiverClient}
 * mock is supplied.
 */
public class RemoteReceiverServerRunner_configureClient_1_STest {

    /**
     * Concrete subclass that simply forwards the protected method so it can be
     * invoked from the test code.
     */
    private static class TestableRunner extends RemoteReceiverServerRunner {

        /**
         * Calls the super‑class constructor with the required arguments.
         *
         * @param listener   the server listener (mocked in the test)
         * @param executor   the executor used by the runner (mocked in the test)
         * @param soTimeout  socket timeout value – any value is acceptable for the test
         */
        TestableRunner(ServerListener<RemoteReceiverClient> listener,
                       Executor executor,
                       int soTimeout) {
            super(listener, executor, soTimeout);
        }

        /**
         * Exposes the protected {@code configureClient} method as public for testing.
         *
         * @param client the client to configure
         * @return the boolean result from the original protected method
         */
        public boolean publicConfigureClient(RemoteReceiverClient client) {
            return configureClient(client);
        }
    }

    @Test
    public void testConfigureClient() throws Exception {
        // Arrange: create the required collaborators as mocks.
        @SuppressWarnings("unchecked")
        ServerListener<RemoteReceiverClient> listener = Mockito.mock(ServerListener.class);
        Executor executor = Mockito.mock(Executor.class);
        RemoteReceiverClient client = Mockito.mock(RemoteReceiverClient.class);

        // The actual configureClient implementation may call client.setSoTimeout(int);
        // we do not need to stub that method – the mock will accept any call.

        // Create the testable runner with a dummy timeout value.
        TestableRunner runner = new TestableRunner(listener, executor, 1000);

        // Act: invoke the exposed method.
        boolean result = runner.publicConfigureClient(client);

        // Assert: the method should return true (successful configuration).
        assertTrue("configureClient should return true for a well‑behaved client", result);
    }
}
