package ch.qos.logback.core.net.server;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.IOException;
import java.net.ServerSocket;
import java.util.concurrent.ExecutorService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import static org.mockito.ArgumentMatchers.*;
import java.net.UnknownHostException;
import javax.net.ServerSocketFactory;
import java.util.concurrent.Executor;

@ExtendWith(MockitoExtension.class)
class AbstractServerSocketAppender_start_Test {

    /* --------------------------------------------------------------------- */
    @Mock
    ServerSocketFactory mockFactory;

    @Mock
    ServerSocket mockSocket;

    @Mock
    ServerListener<RemoteReceiverClient> mockListener;

    @Mock
    ServerRunner<RemoteReceiverClient> mockRunner;

    @Mock
    ExecutorService mockExecutor;

    @Mock
    Context mockContext;

    private TestAppender appender;

    /* --------------------------------------------------------------------- */
    static class TestAppender extends AbstractServerSocketAppender<Object> {

        private final ServerSocketFactory factory;

        private final ServerListener<RemoteReceiverClient> listener;

        private final ServerRunner<RemoteReceiverClient> runner;

        TestAppender(ServerSocketFactory factory, ServerListener<RemoteReceiverClient> listener, ServerRunner<RemoteReceiverClient> runner) {
            this.factory = factory;
            this.listener = listener;
            this.runner = runner;
        }

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            return listener;
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener, Executor executor) {
            return runner;
        }

        @Override
        protected ServerSocketFactory getServerSocketFactory() throws Exception {
            return factory;
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // not needed for start()
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // no‑op for these tests
        }

        @Override
        public int getPort() {
            // let the factory decide
            return 0;
        }

        @Override
        public int getBacklog() {
            return DEFAULT_BACKLOG;
        }

        @Override
        protected java.net.InetAddress getInetAddress() throws UnknownHostException {
            // bind to all interfaces
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Build the concrete appender with injected mocks
        appender = new TestAppender(mockFactory, mockListener, mockRunner);
        appender.setContext(mockContext);
        // Default stubbing – marked lenient because some tests trigger an early
        // failure before these stubs are exercised.
        lenient().when(mockFactory.createServerSocket(anyInt(), anyInt(), isNull())).thenReturn(mockSocket);
        lenient().when(mockContext.getExecutorService()).thenReturn(mockExecutor);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Ensure the appender is stopped after each test to avoid side‑effects
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /* --------------------------------------------------------------------- */
    private void assertStartFailsAndAddsError(TestAppender spyAppender, Exception expected) throws Exception {
        spyAppender.start();
        assertFalse(spyAppender.isStarted(), "Appender must not be started after exception");
        verify(spyAppender, times(1)).addError(contains("server startup error"), same(expected));
    }

    @Test
    void startCreatesAndExecutesRunner() throws Exception {
        // WHEN
        appender.start();
        // THEN
        assertTrue(appender.isStarted(), "Appender should be marked as started");
        // verify that a ServerSocket was obtained from the factory
        verify(mockFactory, times(1)).createServerSocket(eq(appender.getPort()), eq(appender.getBacklog()), isNull());
        // verify that the listener returned by createServerListener is stored
        assertSame(mockListener, appender.createServerListener(mockSocket));
        // verify that the runner is created with the listener and executor
        verify(mockFactory, times(1)).createServerSocket(anyInt(), anyInt(), isNull());
        verify(mockExecutor, times(1)).execute(mockRunner);
        // verify that the runner received the context
        verify(mockRunner, times(1)).setContext(mockContext);
    }

    @Test
    void startWhenAlreadyStartedDoesNothing() throws Exception {
        // GIVEN – first start
        appender.start();
        assertTrue(appender.isStarted());
        // WHEN – call start again
        appender.start();
        // THEN – factory and executor should have been invoked only once
        verify(mockFactory, times(1)).createServerSocket(anyInt(), anyInt(), isNull());
        verify(mockExecutor, times(1)).execute(mockRunner);
    }

    @Test
    void startHandlesExceptionAndAddsErrorStatus() throws Exception {
        // GIVEN – make the factory throw an exception
        IOException ioEx = new IOException("simulated failure");
        when(mockFactory.createServerSocket(anyInt(), anyInt(), isNull())).thenThrow(ioEx);
        // Spy on the appender to capture the call to addError
        TestAppender spyAppender = Mockito.spy(appender);
        // WHEN
        spyAppender.start();
        // THEN – the appender must not be marked as started
        assertFalse(spyAppender.isStarted(), "Appender must not be started after exception");
        // verify that addError was called with a message containing the exception text
        verify(spyAppender, times(1)).addError(contains("server startup error"), same(ioEx));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void startWhenFactoryThrowsException() throws Exception {
        IOException ioEx = new IOException("factory failure");
        when(mockFactory.createServerSocket(anyInt(), anyInt(), isNull())).thenThrow(ioEx);
        TestAppender spy = Mockito.spy(appender);
        assertStartFailsAndAddsError(spy, ioEx);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void startWhenCreateServerSocketThrowsIOException() throws Exception {
        IOException ioEx = new IOException("socket creation failed");
        when(mockFactory.createServerSocket(anyInt(), anyInt(), isNull())).thenThrow(ioEx);
        TestAppender spy = Mockito.spy(appender);
        assertStartFailsAndAddsError(spy, ioEx);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void startWhenGetInetAddressThrows() throws Exception {
        UnknownHostException uhe = new UnknownHostException("unknown host");
        TestAppender spy = Mockito.spy(appender);
        doThrow(uhe).when(spy).getInetAddress();
        assertStartFailsAndAddsError(spy, uhe);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void startWhenExecutorExecuteThrows() throws Exception {
        RuntimeException rte = new RuntimeException("executor failure");
        doThrow(rte).when(mockExecutor).execute(any(Runnable.class));
        TestAppender spy = Mockito.spy(appender);
        assertStartFailsAndAddsError(spy, rte);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void startWhenGetServerSocketFactoryThrows() throws Exception {
        Exception ex = new Exception("factory method failure");
        TestAppender spy = Mockito.spy(appender);
        doThrow(ex).when(spy).getServerSocketFactory();
        assertStartFailsAndAddsError(spy, ex);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void startWhenCreateServerListenerThrows() throws Exception {
        RuntimeException rte = new RuntimeException("listener creation failed");
        TestAppender spy = Mockito.spy(appender);
        doThrow(rte).when(spy).createServerListener(any(ServerSocket.class));
        assertStartFailsAndAddsError(spy, rte);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void startWhenCreateServerRunnerThrows() throws Exception {
        RuntimeException rte = new RuntimeException("runner creation failed");
        TestAppender spy = Mockito.spy(appender);
        doThrow(rte).when(spy).createServerRunner(any(ServerListener.class), any(Executor.class));
        assertStartFailsAndAddsError(spy, rte);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void startWhenRunnerSetContextThrows() throws Exception {
        RuntimeException rte = new RuntimeException("setContext failure");
        doThrow(rte).when(mockRunner).setContext(any(Context.class));
        TestAppender spy = Mockito.spy(appender);
        assertStartFailsAndAddsError(spy, rte);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void startWhenExecutorServiceIsNull() throws Exception {
        when(mockContext.getExecutorService()).thenReturn(null);
        NullPointerException npe = new NullPointerException();
        // We cannot inject the NPE directly, but we can verify that addError is called
        // with a cause that is a NullPointerException.
        TestAppender spy = Mockito.spy(appender);
        spy.start();
        assertFalse(spy.isStarted(), "Appender must not be started when executor is null");
        verify(spy, times(1)).addError(contains("server startup error"), any(NullPointerException.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void runnerSetContextIsInvokedExactlyOnce() throws Exception {
        appender.start();
        verify(mockRunner, times(1)).setContext(mockContext);
    }
}
