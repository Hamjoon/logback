package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.InetAddress;
import java.net.ServerSocket;
import java.util.concurrent.ExecutorService;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AbstractServerSocketAppender_start_1_SBTest {

    /**
     * A minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that delegates all abstract methods to fields that can be set from the test.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        // injectable collaborators
        ServerSocketFactory serverSocketFactory;
        int port = 0;
        int backlog = 0;
        InetAddress inetAddress;
        ServerListener<RemoteReceiverClient> listener;
        ServerRunner runner;
        Context context;
        PreSerializationTransformer<Object> pst;

        @Override
        protected ServerSocketFactory getServerSocketFactory() {
            return serverSocketFactory;
        }

        @Override
        public int getPort() {
            return port;
        }

        @Override
        public int getBacklog() {
            return backlog;
        }

        @Override
        public InetAddress getInetAddress() {
            return inetAddress;
        }

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            return listener;
        }

        @Override
        protected ServerRunner createServerRunner(ServerListener<RemoteReceiverClient> listener,
                                                  ExecutorService executorService) {
            // the test supplies the mock runner; just return it
            return runner;
        }

        @Override
        public PreSerializationTransformer<Object> getPST() {
            return pst;
        }

        @Override
        public void setContext(Context context) {
            this.context = context;
            super.setContext(context);
        }

        @Override
        public Context getContext() {
            return context;
        }
    }

    @Test
    public void testStart() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mocks for all collaborators used inside start()
        ServerSocketFactory mockFactory = mock(ServerSocketFactory.class);
        ServerSocket mockSocket = mock(ServerSocket.class);
        ServerListener<RemoteReceiverClient> mockListener = mock(ServerListener.class);
        ServerRunner mockRunner = mock(ServerRunner.class);
        Context mockContext = mock(Context.class);
        ExecutorService mockExecutor = mock(ExecutorService.class);
        @SuppressWarnings("unchecked")
        PreSerializationTransformer<Object> mockPst = mock(PreSerializationTransformer.class);

        // stub the factory to return the mock socket
        when(mockFactory.createServerSocket(anyInt(), anyInt(), any(InetAddress.class)))
                .thenReturn(mockSocket);

        // create the concrete test appender and inject the mocks
        TestAppender appender = new TestAppender();
        appender.serverSocketFactory = mockFactory;
        appender.port = 12345;
        appender.backlog = 10;
        appender.inetAddress = InetAddress.getByName("127.0.0.1");
        appender.listener = mockListener;
        appender.runner = mockRunner;
        appender.pst = mockPst;
        appender.setContext(mockContext);

        // make the context return the mock executor
        when(mockContext.getExecutorService()).thenReturn(mockExecutor);

        // ----- act -----------------------------------------------------------
        appender.start();

        // ----- assert --------------------------------------------------------
        // verify that the executor was asked to execute the runner
        verify(mockExecutor, times(1)).execute(mockRunner);

        // verify that the appender is now marked as started
        assertTrue("Appender should be started after start()", appender.isStarted());
    }
}
