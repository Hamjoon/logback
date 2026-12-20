package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.net.ServerSocket;

/**
 * Tests the protected {@code configureClient(RemoteReceiverClient)} method of
 * {@link RemoteReceiverServerRunner}. The test creates a real {@code ServerSocket}
 * (bound to an arbitrary free port) so that a concrete instance of
 * {@code RemoteReceiverServerRunner} can be instantiated. A Mockito mock of
 * {@code RemoteReceiverClient} is passed to the method via reflection. The
 * expectation is that the method returns {@code true} indicating successful
 * configuration and does not throw any exception.
 */
public class RemoteReceiverServerRunner_configureClient_1_STest {

    @Test
    public void testConfigureClient() throws Exception {
        // Arrange: create a real ServerSocket (required by the runner's constructor)
        ServerSocket serverSocket = new ServerSocket(0); // 0 => any free port
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(serverSocket);

        // Mock a client – the configureClient implementation may call methods on it,
        // but we do not need to stub any behaviour for this test.
        RemoteReceiverClient mockClient = Mockito.mock(RemoteReceiverClient.class);

        // Use reflection to access the protected method
        Method configureMethod = RemoteReceiverServerRunner.class
                .getDeclaredMethod("configureClient", RemoteReceiverClient.class);
        configureMethod.setAccessible(true);

        // Act: invoke the method
        boolean result = (Boolean) configureMethod.invoke(runner, mockClient);

        // Assert: the method should report successful configuration
        assertTrue("configureClient should return true for a mock client", result);
    }
}
