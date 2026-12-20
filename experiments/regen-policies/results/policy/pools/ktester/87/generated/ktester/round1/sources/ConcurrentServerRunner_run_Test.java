package ch.qos.logback.core.net.server;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentServerRunner_run_Test {

    @Mock
    ServerListener<Client> listenerMock;

    @Mock
    Executor executorMock;

    @Mock
    Client clientMock;

    /**
     * Simple concrete implementation that delegates the decision of
     * {@code configureClient(..)} to a boolean field that the test can set.
     */
    static class TestConcurrentServerRunner extends ConcurrentServerRunner<Client> {

        private final boolean configureResult;

        // optional exception
        private final RuntimeException configureException;

        TestConcurrentServerRunner(ServerListener<Client> listener, Executor executor, boolean configureResult) {
            this(listener, executor, configureResult, null);
        }

        TestConcurrentServerRunner(ServerListener<Client> listener, Executor executor, boolean configureResult, RuntimeException configureException) {
            super(listener, executor);
            this.configureResult = configureResult;
            this.configureException = configureException;
        }

        @Override
        protected boolean configureClient(Client client) {
            if (configureException != null) {
                throw configureException;
            }
            return configureResult;
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the runner always attempts to close the listener.
        verify(listenerMock, atLeastOnce()).close();
    }

    /**
     * Normal execution path:
     * <ol>
     *   <li>listener returns a client</li>
     *   <li>configureClient returns {@code true}</li>
     *   <li>executor executes the wrapper</li>
     *   <li>listener then throws {@link InterruptedException} to stop the loop</li>
     * </ol>
     */
    @Test
    void run_normalFlow() throws Exception {
        // listener returns a client once, then interrupts the loop
        // first iteration
        when(listenerMock.acceptClient()).// first iteration
        thenReturn(// stop the runner
        clientMock).// stop the runner
        thenThrow(new InterruptedException());
        // executor simply runs the supplied Runnable (no exception)
        doAnswer(invocation -> {
            Runnable r = invocation.getArgument(0);
            // simulate execution ConcurrentServerRunner_run_TestClientWrapper
            r.run();
            return null;
        }).when(executorMock).execute(any(Runnable.class));
        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(listenerMock, executorMock, true);
        // runs synchronously in the test thread
        runner.run();
        // verify that the client was handed to the executor
        verify(executorMock, times(1)).execute(any(Runnable.class));
        // client should NOT be closed because configuration succeeded
        verify(clientMock, never()).close();
        // after the loop the runner must report not running
        assertFalse(runner.isRunning(), "Runner should have cleared its running flag");
    }

    /**
     * When {@code configureClient(..)} returns {@code false} the client must be
     * closed and never submitted to the executor.
     */
    @Test
    void run_configurationFails() throws Exception {
        when(listenerMock.acceptClient()).thenReturn(clientMock).thenThrow(new InterruptedException());
        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(listenerMock, executorMock, false);
        runner.run();
        // executor must never be asked to execute a task
        verify(executorMock, never()).execute(any(Runnable.class));
        // client must be closed because configuration failed
        verify(clientMock, times(1)).close();
        assertFalse(runner.isRunning());
    }

    /**
     * If the executor rejects the task, the runner must close the client.
     */
    @Test
    void run_executorRejectsTask() throws Exception {
        when(listenerMock.acceptClient()).thenReturn(clientMock).thenThrow(new InterruptedException());
        doThrow(new RejectedExecutionException("rejected")).when(executorMock).execute(any(Runnable.class));
        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(listenerMock, executorMock, true);
        runner.run();
        // executor was asked once and threw
        verify(executorMock, times(1)).execute(any(Runnable.class));
        // client must be closed because the task could not be scheduled
        verify(clientMock, times(1)).close();
        assertFalse(runner.isRunning());
    }

    /**
     * If the listener throws {@link InterruptedException} immediately,
     * the runner should exit without touching any client.
     */
    @Test
    void run_listenerInterruptedImmediately() throws Exception {
        when(listenerMock.acceptClient()).thenThrow(new InterruptedException());
        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(listenerMock, executorMock, true);
        runner.run();
        // No client interaction at all
        verifyNoInteractions(clientMock);
        // No attempt to schedule a task
        verify(executorMock, never()).execute(any(Runnable.class));
        assertFalse(runner.isRunning());
    }

    /**
     * Listener throws a generic {@link IOException}. The runner should log an error,
     * exit the loop and shut down cleanly.
     */
    @Test
    void run_listenerThrowsUnexpectedException() throws Exception {
        when(listenerMock.acceptClient()).thenThrow(new IOException("I/O failure"));
        // Spy on the runner to verify that addError is called with the expected prefix
        TestConcurrentServerRunner runner = spy(new TestConcurrentServerRunner(listenerMock, executorMock, true));
        runner.run();
        // Verify that the generic exception was logged via addError(...)
        verify(runner).addError(contains("listener: java.io.IOException: I/O failure"));
        // No client should have been touched
        verifyNoInteractions(clientMock);
        // Runner must not be running after the exception
        assertFalse(runner.isRunning());
    }

    /**
     * {@code configureClient(..)} throws a {@link NullPointerException}.
     * The exception should be caught by the outer catch block, logged as an error
     * and cause the runner to shut down.
     */
    @Test
    void run_configureClientThrowsException() throws Exception {
        when(listenerMock.acceptClient()).thenReturn(clientMock);
        // Runner that throws NPE from configureClient
        TestConcurrentServerRunner runner = spy(new TestConcurrentServerRunner(listenerMock, executorMock, true, new NullPointerException("NPE in configure")));
        runner.run();
        // Verify that the exception is reported as a listener error
        verify(runner).addError(contains("listener: java.lang.NullPointerException: NPE in configure"));
        // Client should not be closed because we never reached that branch
        verify(clientMock, never()).close();
        assertFalse(runner.isRunning());
    }

    /**
     * Executor throws an unexpected {@link IllegalStateException}.
     * The exception propagates to the outer catch block, is logged and the runner shuts down.
     */
    @Test
    void run_executorThrowsUnexpectedRuntimeException() throws Exception {
        when(listenerMock.acceptClient()).thenReturn(clientMock);
        doThrow(new IllegalStateException("illegal state")).when(executorMock).execute(any(Runnable.class));
        TestConcurrentServerRunner runner = spy(new TestConcurrentServerRunner(listenerMock, executorMock, true));
        runner.run();
        // Verify that the unexpected runtime exception is logged as a listener error
        verify(runner).addError(contains("listener: java.lang.IllegalStateException: illegal state"));
        // Client should not be closed because the exception occurs before the close call
        verify(clientMock, never()).close();
        assertFalse(runner.isRunning());
    }

    /**
     * {@code client.close()} throws an {@link IOException}. The exception should be
     * caught by the outer catch block, logged and cause shutdown.
     */
    @Test
    void run_clientCloseThrowsException() throws Exception {
        when(listenerMock.acceptClient()).thenReturn(clientMock);
        // configureClient returns false so the runner attempts to close the client
        doThrow(new IOException("close failed")).when(clientMock).close();
        TestConcurrentServerRunner runner = spy(new TestConcurrentServerRunner(listenerMock, executorMock, false));
        runner.run();
        // Verify that the IOException from client.close() is reported as a listener error
        verify(runner).addError(contains("listener: java.io.IOException: close failed"));
        // Ensure that close was indeed attempted
        verify(clientMock).close();
        assertFalse(runner.isRunning());
    }

    /**
     * Listener's {@code close()} method throws an {@link IOException}.
     * Since this call is outside any try‑catch, the exception should propagate out of {@code run()}.
     */
    @Test
    void run_listenerCloseThrowsException() throws Exception {
        // stop after first client
        when(listenerMock.acceptClient()).thenReturn(clientMock).// stop after first client
        thenThrow(new InterruptedException());
        // executor runs the wrapper without error
        doAnswer(invocation -> {
            Runnable r = invocation.getArgument(0);
            r.run();
            return null;
        }).when(executorMock).execute(any(Runnable.class));
        // make listener.close() throw
        doThrow(new IOException("listener close failure")).when(listenerMock).close();
        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(listenerMock, executorMock, true);
        IOException ex = assertThrows(IOException.class, runner::run, "Expected run() to propagate IOException from listener.close()");
        assertEquals("listener close failure", ex.getMessage());
        // The runner should have set its running flag to false before the exception
        assertFalse(runner.isRunning());
        // Verify that the client was handed to the executor (normal path before close)
        verify(executorMock).execute(any(Runnable.class));
    }
}
