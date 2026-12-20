package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * Tests the protected {@code configureClient(RemoteReceiverClient)} method of
 * {@link RemoteReceiverServerRunner}. The test creates a concrete anonymous
 * subclass that exposes the method, injects the required fields via reflection,
 * and verifies that the client is configured correctly.
 */
public class RemoteReceiverServerRunner_configureClient_1_STest {

    @Test
    public void testConfigureClient() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock the client that will be passed to the protected method.
        RemoteReceiverClient mockClient = mock(RemoteReceiverClient.class);

        // Mock a Logback Context – the runner will pass this to the client.
        Context mockContext = mock(Context.class);

        // Mock a ServerListener – required by the constructor but not used in
        // this test.
        @SuppressWarnings("unchecked")
        ServerListener<RemoteReceiverClient> dummyListener = mock(ServerListener.class);

        // Create an anonymous concrete subclass that exposes the protected method.
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(
                dummyListener,
                Executors.newSingleThreadExecutor(),
                0) { // port value is irrelevant for this test

            // expose the protected method as public for the test
            public boolean callConfigureClient(RemoteReceiverClient client) {
                return configureClient(client);
            }

            // Initialise the protected fields of the superclass via reflection.
            {
                // socketTimeout – the value we expect to be passed to the client.
                Field timeoutField = RemoteReceiverServerRunner.class
                        .getDeclaredField("socketTimeout");
                timeoutField.setAccessible(true);
                timeoutField.setInt(this, 1234);

                // context – the Context instance the runner should forward.
                Field contextField = RemoteReceiverServerRunner.class
                        .getDeclaredField("context");
                contextField.setAccessible(true);
                contextField.set(this, mockContext);
            }
        };

        // ----- act -----------------------------------------------------------
        boolean configured = runner.callConfigureClient(mockClient);

        // ----- assert ---------------------------------------------------------
        // The method should report successful configuration.
        assertTrue("configureClient should return true", configured);

        // Verify that the client received the expected configuration calls.
        verify(mockClient).setSocketTimeout(1234);
        verify(mockClient).setContext(mockContext);
        // No other interactions are required for this test.
        verifyNoMoreInteractions(mockClient);
    }
}
