package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.RemoteReceiverServerRunner;
import ch.qos.logback.core.net.server.RemoteReceiverClient;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code configureClient(RemoteReceiverClient)} method of
 * {@link RemoteReceiverServerRunner}. The test accesses the method via reflection,
 * supplies a Mockito mock for {@link RemoteReceiverClient}, and asserts that the
 * method returns {@code true} (the expected result for a successfully configured client).
 */
public class RemoteReceiverServerRunner_configureClient_1_SDTest {

    @Test
    public void testConfigureClient() throws Exception {
        // Arrange: create a runner instance and a mock client
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner();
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
