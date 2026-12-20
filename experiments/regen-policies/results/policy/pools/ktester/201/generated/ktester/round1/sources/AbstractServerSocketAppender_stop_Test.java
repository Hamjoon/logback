package ch.qos.logback.core.net.server;

import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.util.concurrent.Executor;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;

@ExtendWith(MockitoExtension.class)
class AbstractServerSocketAppender_stop_Test {

    private MockContext context;

    @Mock
    private ServerRunner<RemoteReceiverClient> runnerMock;

    @Mock
    private ServerListener<RemoteReceiverClient> listenerMock;

    private InstrumentedServerSocketAppenderBase appender;

    /**
     * Very small mock {@link ch.qos.logback.core.Context} implementation that records the
     * last {@link Status} added. This replaces the missing {@code MockContext} class that
     * originally lived in {@code ch.qos.logback.core.net.mock}.
     */
    private static class MockContext extends ContextBase {

        private Status lastStatus;

        // Overriding addStatus to capture the last status; we deliberately omit @Override
        // to stay compatible with older Logback versions where the method might not be
        // declared in ContextBase.
        public void addStatus(Status status) {
            // Store the status for later inspection.
            this.lastStatus = status;
        }

        Status getLastStatus() {
            return lastStatus;
        }
    }

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender} that injects
     * a pre‑configured {@link ServerListener} and {@link ServerRunner} supplied by the test.
     */
    private static class InstrumentedServerSocketAppenderBase extends AbstractServerSocketAppender<Object> {

        private final ServerListener<RemoteReceiverClient> injectedListener;

        private final ServerRunner<RemoteReceiverClient> injectedRunner;

        InstrumentedServerSocketAppenderBase(ServerListener<RemoteReceiverClient> listener, ServerRunner<RemoteReceiverClient> runner) {
            this.injectedListener = listener;
            this.injectedRunner = runner;
        }

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            return injectedListener;
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener, Executor executor) {
            return injectedRunner;
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // Not needed for stop() tests
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // No post‑processing required for these tests
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        context = new MockContext();
        appender = new InstrumentedServerSocketAppenderBase(listenerMock, runnerMock);
        appender.setContext(context);
    }

    @Test
    void testStopWhenStarted() throws Exception {
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started");
        // stop – normal flow, no exception expected
        appender.stop();
        // runner.stop() should have been called
        verify(runnerMock, times(1)).stop();
        // after stop the appender is no longer started
        assertFalse(appender.isStarted(), "Appender should be stopped");
    }

    @Test
    void testStopThrowsException() throws Exception {
        appender.start();
        assertTrue(appender.isStarted());
        IOException ioException = new IOException("test exception");
        // make runner.stop() throw the exception
        doThrow(ioException).when(runnerMock).stop();
        // invoke stop – the exception must be caught and turned into an ErrorStatus
        appender.stop();
        // verify that stop was attempted
        verify(runnerMock, times(1)).stop();
        // the context should contain an ErrorStatus with the original exception
        Status status = context.getLastStatus();
        assertNotNull(status, "A status should have been recorded");
        assertTrue(status instanceof ErrorStatus, "Status should be an ErrorStatus");
        assertTrue(status.getMessage().contains(ioException.getMessage()), "Error message should contain the exception message");
        assertSame(ioException, status.getThrowable(), "The throwable attached to the status should be the original exception");
    }

    @Test
    void testStopWhenNotStarted() throws Exception {
        // stop without a prior start – runner should never be touched
        appender.stop();
        verify(runnerMock, never()).stop();
        // the appender remains not started
        assertFalse(appender.isStarted(), "Appender should still be not started");
        // no status should have been recorded
        assertNull(context.getLastStatus(), "No status should be logged");
    }

    @Test
    void testStopWhenStarted_andRunnerStopsSuccessfully() throws Exception {
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started");
        // stop – normal flow, no exception expected
        appender.stop();
        // runner.stop() should have been called exactly once
        verify(runnerMock, times(1)).stop();
        // after stop the appender is no longer started (super.stop() was invoked)
        assertFalse(appender.isStarted(), "Appender should be stopped");
        // no error status should be present
        assertNull(context.getLastStatus(), "No error status should be logged");
    }

    @Test
    void testStopWhenStarted_andRunnerThrowsIOException() throws Exception {
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started");
        IOException ioException = new IOException("test exception");
        // make runner.stop() throw the exception
        doThrow(ioException).when(runnerMock).stop();
        // invoke stop – the exception must be caught and turned into an ErrorStatus
        appender.stop();
        // verify that stop was attempted
        verify(runnerMock, times(1)).stop();
        // because the exception is caught, super.stop() must NOT be called;
        // therefore the appender stays in the started state.
        assertTrue(appender.isStarted(), "Appender should remain started because super.stop() was not invoked");
        // the context should contain an ErrorStatus with the original exception
        Status status = context.getLastStatus();
        assertNotNull(status, "A status should have been recorded");
        assertTrue(status instanceof ErrorStatus, "Status should be an ErrorStatus");
        assertTrue(status.getMessage().contains(ioException.getMessage()), "Error message should contain the exception message");
        assertSame(ioException, status.getThrowable(), "The throwable attached to the status should be the original exception");
    }

    @Test
    void testStopWhenStarted_andRunnerThrowsRuntimeException() throws Exception {
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started");
        IllegalStateException runtimeEx = new IllegalStateException("runtime failure");
        doThrow(runtimeEx).when(runnerMock).stop();
        // The unchecked exception should propagate – no error status is created
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> appender.stop(), "Unchecked exception should propagate");
        assertSame(runtimeEx, thrown, "Propagated exception should be the original one");
        // runner.stop() was invoked
        verify(runnerMock, times(1)).stop();
        // super.stop() must NOT have been called, therefore the appender stays started
        assertTrue(appender.isStarted(), "Appender should remain started because super.stop() was not invoked");
        // No error status should be recorded for unchecked exceptions
        assertNull(context.getLastStatus(), "No status should be logged for unchecked exceptions");
    }

    @Test
    void testStopWhenStarted_andRunnerIsNull() throws Exception {
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started");
        // Use reflection to nullify the private 'runner' field
        Field runnerField = AbstractServerSocketAppender.class.getDeclaredField("runner");
        runnerField.setAccessible(true);
        runnerField.set(appender, null);
        // Expect a NullPointerException when stop() tries to invoke runner.stop()
        NullPointerException npe = assertThrows(NullPointerException.class, () -> appender.stop(), "Calling stop() with a null runner should throw NPE");
        // Since the exception occurs before super.stop(), the appender stays started
        assertTrue(appender.isStarted(), "Appender should remain started because super.stop() was not invoked");
        // No error status should be logged for this unchecked exception
        assertNull(context.getLastStatus(), "No status should be logged for NullPointerException");
    }
}
