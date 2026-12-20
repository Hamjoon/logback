package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.util.concurrent.ExecutorService;
import static org.mockito.Mockito.*;

public class AbstractServerSocketAppender_start_1_SBTest {

    @Test
    public void testStart() throws Exception {
        // ----- Mocks ---------------------------------------------------------
        // Context and its executor service
        Context mockContext = mock(Context.class);
        ExecutorService mockExecutor = mock(ExecutorService.class);
        when(mockContext.getExecutorService()).thenReturn(mockExecutor);

        // ServerSocketFactory and the ServerSocket it creates
        ServerSocketFactory mockFactory = mock(ServerSocketFactory.class);
        ServerSocket mockSocket = mock(ServerSocket.class);
        when(mockFactory.createServerSocket(anyInt(), anyInt(), any(InetAddress.class)))
                .thenReturn(mockSocket);

        // ServerListener and ServerRunner
        @SuppressWarnings("unchecked")
        ServerListener<RemoteReceiverClient> mockListener = mock(ServerListener.class);
        @SuppressWarnings("unchecked")
        ServerRunner<RemoteReceiverClient> mockRunner = mock(ServerRunner.class);

        // ----- Concrete appender ---------------------------------------------
        AbstractServerSocketAppender<Object> appender = new AbstractServerSocketAppender<Object>() {

            @Override
            public ServerSocketFactory getServerSocketFactory() {
                return mockFactory;
            }

            @Override
            public int getPort() {
                return 12345;
            }

            @Override
            public int getBacklog() {
                return 0;
            }

            @Override
            public InetAddress getInetAddress() {
                return null;
            }

            @Override
            public PreSerializationTransformer<Object> getPST() {
                // simple identity transformer
                return new PreSerializationTransformer<Object>() {
                    @Override
                    public Object transform(Object event) {
                        return event;
                    }
                };
            }

            @Override
            protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
                // verify that the socket passed is the one we mocked
                assertSame(mockSocket, socket);
                return mockListener;
            }

            @Override
            protected ServerRunner<RemoteReceiverClient> createServerRunner(
                    ServerListener<RemoteReceiverClient> listener,
                    ExecutorService executorService) {
                // verify that the listener passed is the one we mocked
                assertSame(mockListener, listener);
                // verify that the executor passed is the one from the context
                assertSame(mockExecutor, executorService);
                return mockRunner;
            }
        };

        // ----- Wire up the appender -----------------------------------------
        appender.setContext(mockContext);
        // (port, backlog, inetAddress are supplied by the overridden methods)

        // ----- Execute the method under test ---------------------------------
        appender.start();

        // ----- Verify behaviour -----------------------------------------------
        // Appender should be marked as started
        assertTrue("Appender should be started", appender.isStarted());

        // ServerSocketFactory must have been asked to create a socket with the expected args
        verify(mockFactory, times(1))
                .createServerSocket(eq(12345), eq(0), isNull(InetAddress.class));

        // The runner must have been given the context
        verify(mockRunner, times(1)).setContext(eq(mockContext));

        // The runner must have been submitted to the executor
        verify(mockExecutor, times(1)).execute(eq(mockRunner));
    }
}
