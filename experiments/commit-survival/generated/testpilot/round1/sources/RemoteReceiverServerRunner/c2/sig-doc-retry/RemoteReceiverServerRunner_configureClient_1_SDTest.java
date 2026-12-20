package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Method;
import java.net.Socket;
import java.util.concurrent.Executor;

/**
 * Tests for {@link RemoteReceiverServerRunner#configureClient(RemoteReceiverClient)}.
 */
public class RemoteReceiverServerRunner_configureClient_1_SDTest {

    /**
     * A thin concrete subclass that makes {@code getSocket()} public so that the test can
     * interact with it.  The real {@code RemoteReceiverClient} only exposes this method
     * with protected visibility.
     */
    private static class TestRemoteReceiverClient extends RemoteReceiverClient {
        public TestRemoteReceiverClient(Socket socket,
                                        ServerListener<RemoteReceiverClient> listener) {
            super(socket, listener);
        }

        @Override
        public Socket getSocket() {
            return super.getSocket();
        }
    }

    @Test
    public void testConfigureClient() throws Exception {
        // -----------------------------------------------------------------
        // 0) Set‑up the runner – it needs a ServerListener, an Executor and a port
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        ServerListener<RemoteReceiverClient> dummyListener = Mockito.mock(ServerListener.class);
        Executor dummyExecutor = Mockito.mock(Executor.class);
        // the port value is irrelevant for the configureClient test
        RemoteReceiverServerRunner runner = new RemoteReceiverServerRunner(dummyListener,
                                                                          dummyExecutor,
                                                                          0);

        // Obtain the protected method via reflection
        Method configureClientMethod = RemoteReceiverServerRunner.class
                .getDeclaredMethod("configureClient", RemoteReceiverClient.class);
        configureClientMethod.setAccessible(true);

        // -----------------------------------------------------------------
        // 1) Successful configuration – the method should return true
        // -----------------------------------------------------------------
        Socket socketSuccess = Mockito.mock(Socket.class);
        TestRemoteReceiverClient clientSuccess = new TestRemoteReceiverClient(socketSuccess,
                                                                              dummyListener);
        // No exception is thrown by the socket (default Mockito behaviour)
        Object resultSuccess = configureClientMethod.invoke(runner, clientSuccess);
        assertTrue("configureClient should return true when no exception occurs",
                (Boolean) resultSuccess);

        // -----------------------------------------------------------------
        // 2) Failure during configuration – the method should return false
        // -----------------------------------------------------------------
        Socket socketFailure = Mockito.mock(Socket.class);
        TestRemoteReceiverClient clientFailure = new TestRemoteReceiverClient(socketFailure,
                                                                              dummyListener);
        // Simulate an IOException when the runner tries to set a socket option
        Mockito.doThrow(new IOException("simulated I/O error"))
                .when(socketFailure).setSoTimeout(Mockito.anyInt());

        Object resultFailure = configureClientMethod.invoke(runner, clientFailure);
        assertFalse("configureClient should return false when an IOException is thrown",
                (Boolean) resultFailure);
    }
}
