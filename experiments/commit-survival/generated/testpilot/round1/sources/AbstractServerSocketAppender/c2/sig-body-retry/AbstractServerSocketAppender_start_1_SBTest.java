package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.Serializable;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.util.concurrent.ExecutorService;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class AbstractServerSocketAppender_start_1_SBTest {

    /**
     * Verify that {@link AbstractServerSocketAppender#start()} creates the server socket,
     * builds a listener and a runner, registers the runner with the executor service,
     * and finally marks the appender as started.
     */
    @Test
    public void testStart() throws Exception {
        // ----- Mocks for collaborators -------------------------------------------------
        Context mockContext = mock(Context.class);
        ExecutorService mockExecutor = mock(ExecutorService.class);
        when(mockContext.getExecutorService()).thenReturn(mockExecutor);

        ServerSocketFactory mockFactory = mock(ServerSocketFactory.class);
        ServerSocket mockSocket = mock(ServerSocket.class);
        when(mockFactory.createServerSocket(anyInt(), anyInt(), any(InetAddress.class)))
                .thenReturn(mockSocket);

        ServerListener<RemoteReceiverClient> mockListener = mock(ServerListener.class);
        ServerRunner mockRunner = mock(ServerRunner.class);
        // ServerRunner implements Runnable, but we only need to verify interactions.
        doNothing().when(mockRunner).setContext(any(Context.class));

        // ----- Concrete appender under test -------------------------------------------
        TestAppender appender = new TestAppender(mockFactory, mockListener, mockRunner);
        appender.setContext(mockContext);
        appender.setPort(12345);
        appender.setBacklog(10);
        appender.setInetAddress(InetAddress.getByName("127.0.0.1"));

        // ----- Exercise ---------------------------------------------------------------
        appender.start();

        // ----- Verify -----------------------------------------------------------------
        // 1. Server socket creation
        verify(mockFactory).createServerSocket(eq(12345), eq(10), eq(InetAddress.getByName("127.0.0.1")));

        // 2. Listener creation – our TestAppender returns the mockListener directly,
        //    so just verify that the runner was built with it.
        verify(mockRunner).setContext(eq(mockContext));

        // 3. Runner submitted to executor
        ArgumentCaptor<Runnable> runnableCaptor = ArgumentCaptor.forClass(Runnable.class);
        verify(mockExecutor).execute(runnableCaptor.capture());
        assertSame("The runner submitted to the executor must be the one returned by createServerRunner",
                mockRunner, runnableCaptor.getValue());

        // 4. Appender is marked as started
        assertTrue("Appender should be started after successful start()", appender.isStarted());
    }

    // -------------------------------------------------------------------------
    // Helper concrete implementation that injects the mocks.
    // -------------------------------------------------------------------------
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        private final ServerSocketFactory factory;
        private final ServerListener<RemoteReceiverClient> listener;
        private final ServerRunner runner;

        TestAppender(ServerSocketFactory factory,
                     ServerListener<RemoteReceiverClient> listener,
                     ServerRunner runner) {
            this.factory = factory;
            this.listener = listener;
            this.runner = runner;
        }

        @Override
        protected ServerSocketFactory getServerSocketFactory() {
            return factory;
        }

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            // In the real implementation a listener would be built from the socket.
            // For the test we simply return the pre‑configured mock.
            return listener;
        }

        @Override
        protected ServerRunner createServerRunner(ServerListener<RemoteReceiverClient> listener,
                                                  ExecutorService executorService) {
            // Return the pre‑configured mock runner.
            return runner;
        }

        // The abstract base class requires a transformer; we supply a dummy that
        // simply returns the event as a Serializable.
        @Override
        public PreSerializationTransformer<Object> getPST() {
            return o -> (Serializable) o;
        }

        // The abstract base class also requires a method to build the actual
        // remote client; we can return null because it is never used in this test.
        @Override
        protected RemoteReceiverClient buildRemoteReceiverClient(ServerSocket socket) {
            return null;
        }
    }
}
