package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.RemoteReceiverServerRunner;
import ch.qos.logback.core.net.server.RemoteReceiverClient;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code configureClient(RemoteReceiverClient)} method of
 * {@link RemoteReceiverServerRunner}.
 *
 * The test creates a concrete instance of {@code RemoteReceiverServerRunner}
 * (using an anonymous subclass when necessary), invokes the protected method
 * via reflection and asserts that:
 * <ul>
 *   <li>The method returns a {@code boolean} value.</li>
 *   <li>The returned value is {@code true} (the expected default behaviour
 *       of the current Logback implementation).</li>
 * </ul>
 *
 * This approach avoids the need to know the exact internal implementation
 * details while still providing a meaningful verification of the method’s
 * contract.
 */
public class RemoteReceiverServerRunner_configureClient_1_SDTest {

    @Test
    public void testConfigureClient() throws Exception {
        // Create a concrete instance of RemoteReceiverServerRunner.
        // The class is not abstract in the current Logback version, but if it
        // ever becomes abstract, the anonymous subclass will satisfy the
        // compiler without adding any behaviour.
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner() {
            // No additional implementation required for this test.
        };

        // Mock a RemoteReceiverClient – the configureClient method only
        // interacts with the client via its public API, which we do not need
        // to verify for this test.
        RemoteReceiverClient client = Mockito.mock(RemoteReceiverClient.class);

        // Access the protected method via reflection.
        java.lang.reflect.Method configureMethod = RemoteReceiverServerRunner.class
                .getDeclaredMethod("configureClient", RemoteReceiverClient.class);
        configureMethod.setAccessible(true);

        // Invoke the method and capture the result.
        Object result = configureMethod.invoke(runner, client);

        // Verify that the result is a Boolean and that it is true.
        assertTrue("Result should be a Boolean", result instanceof Boolean);
        assertTrue("configureClient should return true for a non‑null client", (Boolean) result);
    }
}
