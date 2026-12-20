package ch.qos.logback.core.net.server;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentServerRunner_run_Test {

    @Mock
    ServerListener<Client> listenerMock;

    @Mock
    Executor executorMock;

    @Mock
    Client clientMock;

    TestRunner runner;

    // Spy on the runner to capture calls to ContextAwareBase methods (addError, addInfo)
    TestRunner runnerSpy;

    /**
     * Concrete runner that delegates {@code configureClient} to a controllable
     * flag. The {@code setRunning} method is left as‑is so that the base class
     * logic can be verified.
     */
    static class TestRunner extends ConcurrentServerRunner<Client> {

        private volatile boolean configureResult = true;

        TestRunner(ServerListener<Client> listener, Executor executor) {
            super(listener, executor);
        }

        void setConfigureResult(boolean result) {
            this.configureResult = result;
        }

        @Override
        protected boolean configureClient(Client client) {
            return configureResult;
        }

        @Override
        protected void setRunning(boolean running) {
            super.setRunning(running);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        runner = new TestRunner(listenerMock, executorMock);
        // Spy on the runner to verify protected methods from ContextAwareBase
        runnerSpy = Mockito.spy(runner);
    }

    private void runRunnerInThread(TestRunner r) throws InterruptedException {
        Thread t = new Thread(r);
        t.start();
        // safety timeout – the test will arrange for termination.
        t.join(5000);
        if (t.isAlive()) {
            // force stop if something went wrong
            t.interrupt();
            t.join();
        }
    }

    @Test
    void run_acceptsClient_andExecutesWhenConfigureSucceeds() throws Exception {
        // Arrange: listener returns a client once, then throws InterruptedException
        // to break the loop.
        // first iteration
        when(listenerMock.acceptClient()).// first iteration
        thenReturn(// exit loop
        clientMock).// exit loop
        thenThrow(new InterruptedException());
        // configureClient will return true (default)
        // executor should receive a Runnable (the actual wrapper is package‑private)
        doAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            assertTrue(arg instanceof Runnable, "Executor should receive a Runnable");
            // No further inspection needed for the wrapper.
            return null;
        }).when(executorMock).execute(any(Runnable.class));
        // Act
        runRunnerInThread(runnerSpy);
        // Assert
        // one client + one to trigger exit
        verify(listenerMock, times(2)).acceptClient();
        verify(executorMock).execute(any(Runnable.class));
        // no errors expected
        verify(runnerSpy, never()).addError(anyString());
        assertFalse(runnerSpy.isRunning(), "Runner should have cleared running flag");
    }

    @Test
    void run_dropsClientWhenConfigureFails() throws Exception {
        // Arrange: configureClient will return false
        runnerSpy.setConfigureResult(false);
        when(listenerMock.acceptClient()).thenReturn(clientMock).thenThrow(new InterruptedException());
        // Act
        runRunnerInThread(runnerSpy);
        // Assert
        verify(listenerMock, times(2)).acceptClient();
        // client.close() should be invoked because configure failed
        verify(clientMock).close();
        // executor should never be asked to execute
        verify(executorMock, never()).execute(any(Runnable.class));
        // an error message should be logged
        verify(runnerSpy).addError(contains("connection dropped"));
    }

    @Test
    void run_dropsClientWhenExecutorRejects() throws Exception {
        // Arrange: executor throws RejectedExecutionException
        when(listenerMock.acceptClient()).thenReturn(clientMock).thenThrow(new InterruptedException());
        doThrow(new RejectedExecutionException("full")).when(executorMock).execute(any(Runnable.class));
        // Act
        runRunnerInThread(runnerSpy);
        // Assert
        verify(listenerMock, times(2)).acceptClient();
        verify(executorMock).execute(any(Runnable.class));
        // client should be closed because execution was rejected
        verify(clientMock).close();
        // an error should be recorded
        verify(runnerSpy).addError(contains("connection dropped"));
    }

    @Test
    void run_cleansUpWhenListenerInterrupted() throws Exception {
        // Arrange: listener throws InterruptedException immediately
        when(listenerMock.acceptClient()).thenThrow(new InterruptedException());
        // Act
        runRunnerInThread(runnerSpy);
        // Assert
        verify(listenerMock).acceptClient();
        // No client handling at all
        verifyNoInteractions(clientMock, executorMock);
        // Runner should have set running flag to false and logged shutdown info
        assertFalse(runnerSpy.isRunning());
        verify(runnerSpy).addInfo(contains("shutting down"));
        // Listener should be closed at the end of run()
        verify(listenerMock).close();
    }

    @Test
    void run_logsErrorWhenListenerThrowsUnexpectedException() throws Exception {
        // Arrange: listener throws a generic RuntimeException
        when(listenerMock.acceptClient()).thenThrow(new RuntimeException("boom"));
        // Act
        runRunnerInThread(runnerSpy);
        // Assert
        verify(listenerMock).acceptClient();
        verify(runnerSpy).addError(contains("listener:"));
        // The runner still clears the running flag and shuts down
        assertFalse(runnerSpy.isRunning());
        verify(listenerMock).close();
    }

    @Test
    void run_normal_flow() throws Exception {
        // listener returns a client once, then throws InterruptedException to stop.
        when(listenerMock.acceptClient()).thenReturn(clientMock).thenThrow(new InterruptedException());
        // executor should receive a Runnable; we only verify the call.
        doNothing().when(executorMock).execute(any(Runnable.class));
        runRunnerInThread(runnerSpy);
        // client + termination trigger
        verify(listenerMock, times(2)).acceptClient();
        verify(executorMock).execute(any(Runnable.class));
        verify(runnerSpy, never()).addError(anyString());
        assertFalse(runnerSpy.isRunning(), "Running flag must be cleared after shutdown");
    }

    @Test
    void run_acceptClient_interrupted() throws Exception {
        // listener throws InterruptedException immediately.
        when(listenerMock.acceptClient()).thenThrow(new InterruptedException());
        runRunnerInThread(runnerSpy);
        verify(listenerMock).acceptClient();
        verifyNoInteractions(clientMock, executorMock);
        assertFalse(runnerSpy.isRunning());
        verify(runnerSpy).addInfo(contains("shutting down"));
        verify(listenerMock).close();
    }

    @Test
    void run_acceptClient_genericException() throws Exception {
        // listener throws a generic RuntimeException.
        when(listenerMock.acceptClient()).thenThrow(new RuntimeException("boom"));
        runRunnerInThread(runnerSpy);
        verify(listenerMock).acceptClient();
        verify(runnerSpy).addError(contains("listener:"));
        assertFalse(runnerSpy.isRunning());
        verify(listenerMock).close();
    }

    @Test
    void run_executor_rejected() throws Exception {
        // executor throws RejectedExecutionException after a client is accepted.
        when(listenerMock.acceptClient()).thenReturn(clientMock).thenThrow(new InterruptedException());
        doThrow(new RejectedExecutionException("full")).when(executorMock).execute(any(Runnable.class));
        runRunnerInThread(runnerSpy);
        verify(listenerMock, times(2)).acceptClient();
        verify(executorMock).execute(any(Runnable.class));
        // client must be closed on rejection
        verify(clientMock).close();
        verify(runnerSpy).addError(contains("connection dropped"));
    }

    @Test
    void run_clientClose_ioException_propagates()throws Exception {
        // configure succeeds, executor accepts the task, but client.close() throws IOException.
        // stop after first iteration
        when(listenerMock.acceptClient()).thenReturn(clientMock).// stop after first iteration
        thenThrow(new InterruptedException());
        // configureClient returns true (default)
        doNothing().when(executorMock).execute(any(Runnable.class));
        // client.close() will be invoked when configure fails or executor rejects.
        // To trigger the close, we make configureClient return false.
        runnerSpy.setConfigureResult(false);
        doThrow(new IOException("client close failed")).when(clientMock).close();
        // Directly invoke run() to capture the propagated IOException.
        IOException thrown = assertThrows(IOException.class, runnerSpy::run, "IOException from client.close() should propagate out of run()");
        assertEquals("client close failed", thrown.getMessage());
        // Since the exception escaped, the finally logic (setRunning false, listener.close)
        // is NOT executed.
        assertTrue(runnerSpy.isRunning(), "Running flag should remain true after abrupt termination");
        verify(listenerMock, never()).close();
    }

    @Test
    void run_listenerClose_ioException_propagates()throws Exception {
        // Normal flow: client accepted, configured, executor executes.
        // cause graceful exit after first loop
        when(listenerMock.acceptClient()).thenReturn(clientMock).// cause graceful exit after first loop
        thenThrow(new InterruptedException());
        doNothing().when(executorMock).execute(any(Runnable.class));
        // listener.close() will throw IOException during shutdown.
        doThrow(new IOException("listener close failed")).when(listenerMock).close();
        // Directly invoke run() to assert the IOException propagates.
        IOException thrown = assertThrows(IOException.class, runnerSpy::run, "IOException from listener.close() should propagate out of run()");
        assertEquals("listener close failed", thrown.getMessage());
        // The runner should have cleared the running flag before attempting to close.
        assertFalse(runnerSpy.isRunning(), "Running flag must be cleared even if listener.close() fails");
        verify(runnerSpy).addInfo(contains("shutting down"));
    }
}