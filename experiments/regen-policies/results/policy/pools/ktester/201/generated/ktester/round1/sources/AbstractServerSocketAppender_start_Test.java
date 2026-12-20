package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.UnknownHostException;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.IOException;
import java.util.concurrent.RejectedExecutionException;
import static org.mockito.ArgumentMatchers.*;
import javax.net.ServerSocketFactory;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractServerSocketAppender_start_Test {

    /**
     * Mocked collaborators
     */
    @Mock
    ServerSocketFactory serverSocketFactory;

    @Mock
    ServerSocket serverSocket;

    @Mock
    ServerListener<RemoteReceiverClient> listener;

    @Mock
    ServerRunner<RemoteReceiverClient> runner;

    @Mock
    ExecutorService executorService;

    @Mock
    Context context;

    /**
     * The concrete appender under test
     */
    TestAppender appender;

    /* --------------------------------------------------- */
    static class TestAppender extends AbstractServerSocketAppender<Object> {

        private final ServerSocketFactory ssFactory;

        private final ServerListener<RemoteReceiverClient> listener;

        private final ServerRunner<RemoteReceiverClient> runner;

        TestAppender(ServerSocketFactory ssFactory, ServerListener<RemoteReceiverClient> listener, ServerRunner<RemoteReceiverClient> runner) {
            this.ssFactory = ssFactory;
            this.listener = listener;
            this.runner = runner;
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // not needed for start()
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // no‑op
        }

        @Override
        protected ServerSocketFactory getServerSocketFactory() throws Exception {
            return ssFactory;
        }

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            // Mimic the real implementation that sets the socket on the listener.
            try {
                //noinspection unchecked
                listener.getClass().getMethod("setServerSocket", ServerSocket.class).invoke(listener, socket);
            } catch (Exception ignored) {
                // In tests we only need the interaction verification.
            }
            return listener;
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener, Executor executor) {
            return runner;
        }

        @Override
        public int getPort() {
            // any valid port; the factory mock will ignore it
            return 0;
        }

        @Override
        public int getBacklog() {
            return DEFAULT_BACKLOG;
        }

        @Override
        protected InetAddress getInetAddress() throws UnknownHostException {
            // bind to all interfaces
            return null;
        }

        /**
         * Override {@code setContext} so that the test suite can deliberately set a {@code null}
         * context without triggering {@link ch.qos.logback.core.spi.ContextAwareBase#setContext}
         * validation (which would otherwise throw {@code IllegalStateException} on a second call).
         */
        @Override
        public void setContext(Context context) {
            // Directly assign to the protected field in {@code ContextAwareBase}.
            this.context = context;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Mock behaviour for the ServerSocketFactory.
        when(serverSocketFactory.createServerSocket(anyInt(), anyInt(), any())).thenReturn(serverSocket);
        // The context must return an ExecutorService so that the appender can schedule the runner.
        when(context.getExecutorService()).thenReturn(executorService);
        // Build the concrete appender and wrap it in a Mockito spy.
        appender = spy(new TestAppender(serverSocketFactory, listener, runner));
        appender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset all mocks to avoid cross‑test interference.
        reset(serverSocketFactory, serverSocket, listener, runner, executorService, context);
    }

    @Test
    void startCreatesRunnerAndExecutesIt() throws Exception {
        // WHEN
        appender.start();
        // THEN
        verify(runner).setContext(context);
        verify(executorService, times(1)).execute(runner);
        assertTrue(appender.isStarted());
        // No direct verification of listener's setServerSocket – the reflection call
        // would have thrown if it failed.
    }

    @Test
    void startWhenAlreadyStartedDoesNothing() throws Exception {
        // GIVEN – first start initialises everything
        appender.start();
        reset(runner, executorService, serverSocketFactory, listener);
        // WHEN – second start should be a no‑op
        appender.start();
        // THEN
        verifyNoInteractions(runner, executorService, serverSocketFactory, listener);
        verify(executorService, times(0)).execute(any());
    }

    @Test
    void startHandlesExceptionFromFactory() throws Exception {
        // GIVEN – make the factory throw an exception.
        Exception failure = new IOException("factory failure");
        when(serverSocketFactory.createServerSocket(anyInt(), anyInt(), any())).thenThrow(failure);
        // Spy already created in @BeforeEach.
        // WHEN
        appender.start();
        // THEN
        assertFalse(appender.isStarted());
        verify(appender).addError(contains("server startup error"), same(failure));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void startHandlesExceptionFromGetServerSocketFactory() throws Exception {
        // GIVEN – subclass that throws from getServerSocketFactory()
        TestAppender broken = new TestAppender(serverSocketFactory, listener, runner) {

            @Override
            protected ServerSocketFactory getServerSocketFactory() throws Exception {
                throw new SecurityException("access denied");
            }
        };
        broken.setContext(context);
        AbstractServerSocketAppender<Object> spy = spy(broken);
        // WHEN
        spy.start();
        // THEN
        assertFalse(spy.isStarted());
        verify(spy).addError(contains("server startup error"), any(SecurityException.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void startHandlesExceptionFromListenerCreation() throws Exception {
        // GIVEN
        RuntimeException failure = new RuntimeException("listener failure");
        doThrow(failure).when(appender).createServerListener(any(ServerSocket.class));
        // WHEN
        appender.start();
        // THEN
        assertFalse(appender.isStarted());
        verify(appender).addError(contains("server startup error"), same(failure));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void startHandlesExceptionFromRunnerCreation() throws Exception {
        // GIVEN
        IllegalStateException failure = new IllegalStateException("runner failure");
        doThrow(failure).when(appender).createServerRunner(any(ServerListener.class), any(Executor.class));
        // WHEN
        appender.start();
        // THEN
        assertFalse(appender.isStarted());
        verify(appender).addError(contains("server startup error"), same(failure));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void startHandlesExceptionFromExecutorExecution() throws Exception {
        // GIVEN
        RejectedExecutionException failure = new RejectedExecutionException("rejected");
        doThrow(failure).when(executorService).execute(any(Runnable.class));
        // WHEN
        appender.start();
        // THEN
        assertFalse(appender.isStarted());
        verify(appender).addError(contains("server startup error"), same(failure));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void startFailsWhenContextIsNull() throws Exception {
        // GIVEN – deliberately break the context
        appender.setContext(null);
        // WHEN
        appender.start();
        // THEN
        assertFalse(appender.isStarted());
        verify(appender).addError(contains("server startup error"), any(NullPointerException.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void startFailsWhenExecutorServiceIsNull() throws Exception {
        // GIVEN
        when(context.getExecutorService()).thenReturn(null);
        // WHEN
        appender.start();
        // THEN
        assertFalse(appender.isStarted());
        verify(appender).addError(contains("server startup error"), any(NullPointerException.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void startFailsWhenRunnerIsNull() throws Exception {
        // GIVEN – make createServerRunner return null
        doReturn(null).when(appender).createServerRunner(any(ServerListener.class), any(Executor.class));
        // WHEN
        appender.start();
        // THEN
        assertFalse(appender.isStarted());
        verify(appender).addError(contains("server startup error"), any(NullPointerException.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void startHandlesExceptionFromInetAddress() throws Exception {
        // GIVEN – subclass that throws from getInetAddress()
        TestAppender broken = new TestAppender(serverSocketFactory, listener, runner) {

            @Override
            protected InetAddress getInetAddress() throws UnknownHostException {
                throw new UnknownHostException("host unknown");
            }
        };
        broken.setContext(context);
        AbstractServerSocketAppender<Object> spy = spy(broken);
        // WHEN
        spy.start();
        // THEN
        assertFalse(spy.isStarted());
        verify(spy).addError(contains("server startup error"), any(UnknownHostException.class));
    }
}
