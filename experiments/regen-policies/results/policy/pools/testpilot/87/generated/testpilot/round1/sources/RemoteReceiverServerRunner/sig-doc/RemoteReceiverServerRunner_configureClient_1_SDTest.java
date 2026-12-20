package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.net.server.RemoteReceiverClient;
import ch.qos.logback.core.net.server.RemoteReceiverServerRunner;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code configureClient(RemoteReceiverClient)} method of
 * {@link RemoteReceiverServerRunner}.
 */
public class RemoteReceiverServerRunner_configureClient_1_SDTest {

    @Test
    public void testConfigureClient() throws Exception {
        // Arrange: mock the Logback context and the client that will be configured.
        Context mockContext = Mockito.mock(Context.class);
        RemoteReceiverClient mockClient = Mockito.mock(RemoteReceiverClient.class);

        // Use a concrete subclass that exposes the protected method.
        TestableRunner runner = new TestableRunner();
        runner.setContext(mockContext);

        // Act: invoke the method under test.
        boolean configured = runner.configureClientPublic(mockClient);

        // Assert: the method should return true and must have set the context on the client.
        assertTrue("configureClient should return true", configured);
        Mockito.verify(mockClient, Mockito.times(1)).setContext(mockContext);
    }

    /**
     * A minimal concrete subclass that makes the protected {@code configureClient}
     * method publicly accessible for testing.
     */
    private static class TestableRunner extends RemoteReceiverServerRunner {
        /**
         * Delegates to the protected {@code configureClient} implementation.
         *
         * @param client the client to configure
         * @return the boolean result from the original method
         */
        public boolean configureClientPublic(RemoteReceiverClient client) {
            return super.configureClient(client);
        }
    }
}
