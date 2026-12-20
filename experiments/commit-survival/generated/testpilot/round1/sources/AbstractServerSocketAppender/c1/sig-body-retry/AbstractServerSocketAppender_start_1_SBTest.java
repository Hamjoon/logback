package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.net.ServerListener;
import ch.qos.logback.core.net.ServerRunner;
import ch.qos.logback.core.net.ServerSocketFactory;
import ch.qos.logback.core.net.server.Client;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.InetAddress;
import java.net.ServerSocket;
import java.util.concurrent.ExecutorService;

import static org.junit.Assert.assertTrue;

/**
 * Tests the {@code start()} method of {@link AbstractServerSocketAppender}.
 */
public class AbstractServerSocketAppender_start_1_SBTest {

    /**
     * Verifies that {@code start()} creates a server socket, builds a listener and a runner,
     * registers the runner with the executor service, sets the context on the runner and
     * finally marks the appender as started.
     */
    @Test
    public void testStart() throws Exception {
        // ----- Mocks ---------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        ExecutorService mockExecutor = Mockito.mock(ExecutorService.class);
        Mockito.when(mockContext.getExecutorService()).thenReturn(mockExecutor);

        ServerSocketFactory mockFactory = Mockito.mock(ServerSocketFactory.class);
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);
        Mockito.when(mockFactory.createServerSocket(Mockito.anyInt(),
                                                    Mockito.anyInt(),
                                                    Mockito.any()))
               .thenReturn(mockSocket);

        @SuppressWarnings("unchecked")
        ServerListener<Client> mockListener = Mockito.mock(ServerListener.class);

        ServerRunner mockRunner = Mockito.mock(ServerRunner.class);

        // ----- Test appender -------------------------------------------------
        TestAppender appender = new TestAppender(mockFactory, mockListener, mockRunner);
        appender.setContext(mockContext);
        appender.start();

        // ----- Verifications -------------------------------------------------
        // verify that a server socket was requested with the values supplied by the appender
        Mockito.verify(mockFactory).createServerSocket(Mockito.eq(0),
                                                       Mockito.eq(0),
                                                       Mockito.isNull());

        // verify that the runner received the context
        Mockito.verify(mockRunner).setContext(mockContext);

        // verify that the runner was submitted to the executor service
        Mockito.verify(mockExecutor).execute(mockRunner);

        // finally, the appender must be marked as started
        assertTrue(appender.isStarted());
    }

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that returns the supplied mocks.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Client> {

        private final ServerSocketFactory factory;
        private final ServerListener<Client> listener;
        private final ServerRunner runner;

        TestAppender(ServerSocketFactory factory,
                     ServerListener<Client> listener,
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
        public int getPort() {
            return 0; // dummy value – not used by the test
        }

        @Override
        public int getBacklog() {
            return 0; // dummy value – not used by the test
        }

        @Override
        public InetAddress getInetAddress() {
            return null; // dummy value – not used by the test
        }

        @Override
        protected ServerListener<Client> createServerListener(ServerSocket socket) {
            return listener;
        }

        @Override
        protected ServerRunner createServerRunner(ServerListener<Client> listener,
                                                  java.util.concurrent.ExecutorService executor) {
            return runner;
        }

        @Override
        protected void append(Client eventObject) {
            // No‑op – not needed for this test
        }

        /**
         * The original {@code AbstractServerSocketAppender} defines an abstract
         * {@code getPST()} method (used internally for thread naming).  For the
         * purpose of this test we can safely return {@code null}.
         */
        @Override
        protected String getPST() {
            return null;
        }
    }
}
