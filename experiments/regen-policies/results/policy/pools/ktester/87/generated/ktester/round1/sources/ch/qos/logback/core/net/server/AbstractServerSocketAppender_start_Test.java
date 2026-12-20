package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.util.concurrent.Executor;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import javax.net.ServerSocketFactory;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractServerSocketAppender_start_Test {

    @Mock
    ServerSocketFactory serverSocketFactory;

    @Mock
    ServerSocket serverSocket;

    @Mock
    ServerListener<RemoteReceiverClient> listener;

    @Mock
    ServerRunner<RemoteReceiverClient> runner;

    @Mock
    Context context;

    @Mock
    Executor executor;

    TestableServerSocketAppender appender;

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that allows us to inject mocks for the protected factory / listener /
     * runner creation methods.
     */
    static class TestableServerSocketAppender extends AbstractServerSocketAppender<Object> {

        private final ServerSocketFactory factory;

        private final ServerListener<RemoteReceiverClient> listener;

        private final ServerRunner<RemoteReceiverClient> runner;

        TestableServerSocketAppender(ServerSocketFactory factory, ServerListener<RemoteReceiverClient> listener, ServerRunner<RemoteReceiverClient> runner) {
            this.factory = factory;
            this.listener = listener;
            this.runner = runner;
        }

        @Override
        protected ServerSocketFactory getServerSocketFactory() throws Exception {
            return factory;
        }

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            return listener;
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener, Executor executor) {
            return runner;
        }

        // -----------------------------------------------------------------
        // Abstract members required by AppenderBase
        // -----------------------------------------------------------------
        @Override
        protected void append(Object event) {
            // no‑op – not needed for start() tests
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // not used in these tests
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // no‑op
        }

        // expose the runner for verification (optional)
        ServerRunner<RemoteReceiverClient> getInjectedRunner() {
            return runner;
        }
    }

    /**
     * Variant that throws an exception from {@code getServerSocketFactory()}.
     */
    static class ExceptionFactoryAppender extends TestableServerSocketAppender {

        ExceptionFactoryAppender(ServerSocketFactory factory, ServerListener<RemoteReceiverClient> listener, ServerRunner<RemoteReceiverClient> runner) {
            super(factory, listener, runner);
        }

        @Override
        protected ServerSocketFactory getServerSocketFactory() throws Exception {
            throw new IOException("factory failure");
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Lenient stubbing – some tests deliberately avoid socket creation.
        lenient().when(serverSocketFactory.createServerSocket(anyInt(), anyInt(), // matches null as well
        any())).thenReturn(serverSocket);
        // Context must return an executor service
//         when(context.getExecutorService()).thenReturn(executor);
        appender = new TestableServerSocketAppender(serverSocketFactory, listener, runner);
        appender.setContext(context);
        // use default port/backlog (0 & DEFAULT_BACKLOG) – they are fine for the test
    }

    @Test
    void startCreatesRunnerAndExecutesIt() throws Exception {
        // WHEN
        appender.start();
        // THEN
        verify(serverSocketFactory, times(1)).createServerSocket(eq(appender.getPort()), eq(appender.getBacklog()), any());
        verify(runner, times(1)).setContext(context);
        verify(executor, times(1)).execute(runner);
        assertTrue(appender.isStarted(), "Appender should be started");
    }

    @Test
    void startWhenAlreadyStartedDoesNothingExtra() throws Exception {
        // GIVEN – start once
        appender.start();
        clearInvocations(serverSocketFactory, runner, executor);
        // WHEN – start again
        appender.start();
        // THEN – no additional interactions with the collaborators
        verifyNoInteractions(serverSocketFactory);
        verifyNoInteractions(runner);
        verifyNoInteractions(executor);
        assertTrue(appender.isStarted());
    }

    @Test
    void startHandlesExceptionAndAddsErrorStatus() throws Exception {
        // GIVEN – make the factory throw an exception
        IOException ioException = new IOException("simulated failure");
        when(serverSocketFactory.createServerSocket(anyInt(), anyInt(), any())).thenThrow(ioException);
        TestableServerSocketAppender spyAppender = spy(appender);
        // WHEN
        spyAppender.start();
        // THEN
        verify(spyAppender, times(1)).addError(contains("server startup error"), eq(ioException));
        assertFalse(spyAppender.isStarted(), "Appender should not be started after a failure");
    }

    @Test
    void startWhenListenerCreationFailsAddsError() throws Exception {
        // GIVEN – make createServerListener throw a RuntimeException
        TestableServerSocketAppender spyAppender = spy(appender);
        RuntimeException listenerException = new RuntimeException("listener failure");
        doThrow(listenerException).when(spyAppender).createServerListener(any(ServerSocket.class));
        // WHEN
        spyAppender.start();
        // THEN
        verify(spyAppender, times(1)).addError(contains("server startup error"), eq(listenerException));
        assertFalse(spyAppender.isStarted());
        verifyNoInteractions(runner, executor);
    }

    @Test
    void startWhenRunnerCreationFailsAddsError() throws Exception {
        // GIVEN – make createServerRunner throw an IllegalStateException
        TestableServerSocketAppender spyAppender = spy(appender);
        IllegalStateException runnerException = new IllegalStateException("runner failure");
        doThrow(runnerException).when(spyAppender).createServerRunner(any(), any());
        // WHEN
        spyAppender.start();
        // THEN
        verify(spyAppender, times(1)).addError(contains("server startup error"), eq(runnerException));
        assertFalse(spyAppender.isStarted());
        verifyNoInteractions(runner, executor);
    }

    @Test
    void startWhenExecutorThrowsAddsError() throws Exception {
        // GIVEN – executor.execute throws a RuntimeException
        RuntimeException execException = new RuntimeException("executor failure");
        doThrow(execException).when(executor).execute(any());
        TestableServerSocketAppender spyAppender = spy(appender);
        // WHEN
        spyAppender.start();
        // THEN
        verify(spyAppender, times(1)).addError(contains("server startup error"), eq(execException));
        assertFalse(spyAppender.isStarted());
        verify(runner, times(1)).setContext(context);
    }

    @Test
    void startWhenGetServerSocketFactoryThrowsAddsError() throws Exception {
        // GIVEN – an appender whose getServerSocketFactory throws
        ExceptionFactoryAppender faultyAppender = new ExceptionFactoryAppender(serverSocketFactory, listener, runner);
        faultyAppender.setContext(context);
        ExceptionFactoryAppender spyAppender = spy(faultyAppender);
        // WHEN
        spyAppender.start();
        // THEN
        verify(spyAppender, times(1)).addError(contains("server startup error"), any(IOException.class));
        assertFalse(spyAppender.isStarted());
        verifyNoInteractions(listener, runner, executor);
    }
}