package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.RemoteReceiverServerRunner;
import ch.qos.logback.core.net.server.RemoteReceiverClient;
import ch.qos.logback.core.net.server.ServerListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.concurrent.Executor;

/**
 * Tests the protected {@code configureClient(RemoteReceiverClient)} method of
 * {@link RemoteReceiverServerRunner}. The test accesses the method via reflection,
 * supplies a Mockito mock for {@link RemoteReceiverClient}, and asserts that the
 * method returns {@code true} (the expected result for a successfully configured client).
 */
public class RemoteReceiverServerRunner_configureClient_1_SDTest {

    @Test
    public void testConfigureClient() throws Exception {
        // Arrange: create the required constructor arguments
        @SuppressWarnings("unchecked")
        ServerListener<RemoteReceiverClient> listener = Mockito.mock(ServerListener.class);
        Executor executor = Mockito.mock(Executor.class);
        int port = 0; // any valid port number for the test

        // Create the runner instance with the mocked dependencies
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(listener, executor, port);

        // Mock the client that will be passed to the protected method
        RemoteReceiverClient client = Mockito.mock(RemoteReceiverClient.class);

        // Act: invoke the protected method via reflection
        Method configureClientMethod = RemoteReceiverServerRunner.class
                .getDeclaredMethod("configureClient", RemoteReceiverClient.class);
        configureClientMethod.setAccessible(true);
        boolean result = (Boolean) configureClientMethod.invoke(runner, client);

        // Assert: the method should report successful configuration
        assertTrue("configureClient should return true for a mock client", result);
    }
}
