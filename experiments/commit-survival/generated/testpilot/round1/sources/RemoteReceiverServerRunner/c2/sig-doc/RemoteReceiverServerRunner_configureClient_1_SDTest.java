package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.RemoteReceiverServerRunner;
import ch.qos.logback.core.net.server.RemoteReceiverClient;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.IOException;
import java.lang.reflect.Method;
import java.net.Socket;

/**
 * Tests for {@link RemoteReceiverServerRunner#configureClient(RemoteReceiverClient)}.
 */
public class RemoteReceiverServerRunner_configureClient_1_SDTest {

    @Test
    public void testConfigureClient() throws Exception {
        // Create a concrete instance of RemoteReceiverServerRunner (it is not abstract in Logback)
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner() {};

        // Obtain the protected method via reflection
        Method configureClientMethod = RemoteReceiverServerRunner.class
                .getDeclaredMethod("configureClient", RemoteReceiverClient.class);
        configureClientMethod.setAccessible(true);

        // -----------------------------------------------------------------
        // 1) Successful configuration – the method should return true
        // -----------------------------------------------------------------
        RemoteReceiverClient clientSuccess = Mockito.mock(RemoteReceiverClient.class);
        Socket socketSuccess = Mockito.mock(Socket.class);
        // RemoteReceiverClient is expected to expose the underlying socket via getSocket()
        Mockito.when(clientSuccess.getSocket()).thenReturn(socketSuccess);
        // No exception is thrown by the socket methods (default Mockito behaviour)

        Object resultSuccess = configureClientMethod.invoke(runner, clientSuccess);
        assertTrue("configureClient should return true when no exception occurs", (Boolean) resultSuccess);

        // -----------------------------------------------------------------
        // 2) Failure during configuration – the method should return false
        // -----------------------------------------------------------------
        RemoteReceiverClient clientFailure = Mockito.mock(RemoteReceiverClient.class);
        Socket socketFailure = Mockito.mock(Socket.class);
        Mockito.when(clientFailure.getSocket()).thenReturn(socketFailure);
        // Simulate an IOException when the runner tries to set a socket option
        Mockito.doThrow(new IOException("simulated I/O error"))
                .when(socketFailure).setSoTimeout(Mockito.anyInt());

        Object resultFailure = configureClientMethod.invoke(runner, clientFailure);
        assertFalse("configureClient should return false when an IOException is thrown", (Boolean) resultFailure);
    }
}
