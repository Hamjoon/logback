package ch.qos.logback.core.net.server;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicReference;

@ExtendWith(MockitoExtension.class)
class ConcurrentServerRunner_run_Test {

    @Mock
//     ServerListener<Client> listenerMock;

    @Mock
    Executor executorMock;

    @Mock
    Client clientMock;

    /**
     * Minimal {@link Client} used in the tests.
     */
    private interface Client extends AutoCloseable {

        void close();
    }

    /**
     * A concrete runner that delegates {@code configureClient} to a supplied flag.
     */
//     private static class TestRunner extends ConcurrentServerRunner<Client> {

        private final boolean configureResult;

//         TestRunner(ServerListener<Client> listener, Executor executor, boolean configureResult) {
            super(listener, executor);
            this.configureResult = configureResult;
        }

        @Override
        protected boolean configureClient(Client client) {
            return configureResult;
        }
    }

    /**
     * Runner that throws from {@code configureClient}.
     */
//     private static class ThrowingConfigureRunner extends ConcurrentServerRunner<Client> {

//         ThrowingConfigureRunner(ServerListener<Client> listener, Executor executor) {
            super(listener, executor);
        }

        @Override
        protected boolean configureClient(Client client) {
            throw new RuntimeException("boom");
        }
    }

    /**
     * Helper that runs a {@link Runnable} in its own thread and provides a
     * convenient way to interrupt it and capture uncaught exceptions.
     */
    private static class RunnerThread {

        private final Thread thread;

        private final AtomicReference<Throwable> uncaught = new AtomicReference<>();

        RunnerThread(Runnable target) {
            thread = new Thread(() -> {
                try {
                    target.run();
                } catch (Throwable t) {
                    uncaught.set(t);
                    throw t;
                }
            }, "ConcurrentServerRunner-test-thread");
        }

        void start() {
            thread.start();
        }

        void interruptAndJoin(long timeoutMs) throws InterruptedException {
            thread.interrupt();
            thread.join(timeoutMs);
        }

        boolean isAlive() {
            return thread.isAlive();
        }

        Throwable getUncaught() {
            return uncaught.get();
        }
    }

    @Test
    void run_successfulClientExecution() throws Exception {
        // --- arrange --------------------------------------------------------
        // first client
        when(listenerMock.acceptClient()).thenReturn(// stop loop
        clientMock).thenThrow(new InterruptedException());
        // executor runs the wrapper synchronously
        doAnswer(invocation -> {
            Runnable r = invocation.getArgument(0);
            r.run();
            return null;
        }).when(executorMock).execute(any(Runnable.class));
        TestRunner runner = spy(new TestRunner(listenerMock, executorMock, true));
        RunnerThread runnerThread = new RunnerThread(runner);
        // --- act ------------------------------------------------------------
        runnerThread.start();
        Thread.sleep(50);
        // --- assert ---------------------------------------------------------
        verify(runner).addInfo(startsWith("listening on"));
        verify(listenerMock, times(1)).acceptClient();
        verify(executorMock, times(1)).execute(any(Runnable.class));
        // client stays open
        verify(clientMock, never()).close();
        verify(runner).setRunning(true);
        verify(runner).setRunning(false);
        verify(listenerMock, times(1)).close();
        // --- clean up -------------------------------------------------------
        runnerThread.interruptAndJoin(1000);
        assertFalse(runnerThread.isAlive(), "Runner thread should have terminated");
    }

    @Test
    void run_clientRejectedByConfigureClient() throws Exception {
        // Arrange: configureClient returns false, so client must be closed and not handed to executor
        when(listenerMock.acceptClient()).thenReturn(clientMock).thenThrow(new InterruptedException());
        TestRunner runner = new TestRunner(listenerMock, executorMock, false);
        RunnerThread runnerThread = new RunnerThread(runner);
        // Act
        runnerThread.start();
        Thread.sleep(50);
        // Assert
        verify(listenerMock, times(1)).acceptClient();
        verify(executorMock, never()).execute(any(Runnable.class));
        // client closed because configureClient returned false
        verify(clientMock, times(1)).close();
        verify(listenerMock, times(1)).close();
        // Clean up
        runnerThread.interruptAndJoin(1000);
        assertFalse(runnerThread.isAlive());
    }

    @Test
    void run_clientRejectedWhenExecutorThrows() throws Exception {
        // Arrange: executor throws RejectedExecutionException
        when(listenerMock.acceptClient()).thenReturn(clientMock).thenThrow(new InterruptedException());
        doThrow(new RejectedExecutionException("rejected")).when(executorMock).execute(any(Runnable.class));
        TestRunner runner = new TestRunner(listenerMock, executorMock, true);
        RunnerThread runnerThread = new RunnerThread(runner);
        // Act
        runnerThread.start();
        Thread.sleep(50);
        // Assert
        verify(listenerMock, times(1)).acceptClient();
        verify(executorMock, times(1)).execute(any(Runnable.class));
        // client closed because executor rejected it
        verify(clientMock, times(1)).close();
        verify(listenerMock, times(1)).close();
        // Clean up
        runnerThread.interruptAndJoin(1000);
        assertFalse(runnerThread.isAlive());
    }

    @Test
    void run_exitsWhenThreadInterrupted() throws Exception {
        // Arrange: listener will block on acceptClient until interrupted.
        CountDownLatch acceptCalled = new CountDownLatch(1);
        when(listenerMock.acceptClient()).thenAnswer(invocation -> {
            acceptCalled.countDown();
            try {
                Thread.sleep(Long.MAX_VALUE);
            } catch (InterruptedException e) {
                throw e;
            }
            // never reached
            return null;
        });
        TestRunner runner = new TestRunner(listenerMock, executorMock, true);
        RunnerThread runnerThread = new RunnerThread(runner);
        // Act
        runnerThread.start();
        assertTrue(acceptCalled.await(1, TimeUnit.SECONDS), "acceptClient should have been called");
        // Interrupt the runner thread to trigger shutdown
        runnerThread.interruptAndJoin(2000);
        // Assert
        verify(listenerMock, times(1)).close();
        verifyNoInteractions(executorMock, clientMock);
        assertFalse(runnerThread.isAlive(), "Runner thread should have terminated after interruption");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void run_unexpectedExceptionFromListener() throws Exception {
        when(listenerMock.acceptClient()).thenThrow(new RuntimeException("boom"));
        TestRunner runner = spy(new TestRunner(listenerMock, executorMock, true));
        RunnerThread runnerThread = new RunnerThread(runner);
        runnerThread.start();
        // let the thread finish
        runnerThread.interruptAndJoin(1000);
        verify(runner).addError(startsWith("listener: "));
        verify(runner).setRunning(true);
        verify(runner).setRunning(false);
        verify(listenerMock).close();
        verifyNoInteractions(executorMock, clientMock);
        assertFalse(runnerThread.isAlive());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void run_multipleClientsMixedOutcomes() throws Exception {
        // three distinct client mocks
        Client client1 = mock(Client.class);
        Client client2 = mock(Client.class);
        Client client3 = mock(Client.class);
        // first iteration
        when(listenerMock.acceptClient()).thenReturn(// first
        client1).thenReturn(// second
        client2).thenReturn(// third
        client3).thenThrow(new InterruptedException());
        // spy runner to customise configureClient per client
        TestRunner baseRunner = new TestRunner(listenerMock, executorMock, true);
        TestRunner runner = spy(baseRunner);
        doReturn(true).when(runner).configureClient(client1);
        doReturn(false).when(runner).configureClient(client2);
        doReturn(true).when(runner).configureClient(client3);
        // executor: succeed for first, reject for third
        doAnswer(invocation -> {
            Runnable r = invocation.getArgument(0);
            r.run();
            return null;
        }).doThrow(new RejectedExecutionException("rejected")).when(executorMock).execute(any(Runnable.class));
        RunnerThread runnerThread = new RunnerThread(runner);
        runnerThread.start();
        Thread.sleep(100);
        // first client executed
        verify(executorMock, times(1)).execute(any(Runnable.class));
        verify(client1, never()).close();
        // second client rejected by configureClient
        verify(runner).addError(contains(client2.toString()));
        verify(client2, times(1)).close();
        // third client rejected by executor
        verify(runner, times(2)).addError(contains(": connection dropped"));
        verify(client3, times(1)).close();
        // shutdown checks
        verify(runner).setRunning(true);
        verify(runner).setRunning(false);
        verify(listenerMock).close();
        runnerThread.interruptAndJoin(1000);
        assertFalse(runnerThread.isAlive());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void run_configureClientThrowsRuntimeException() throws Exception {
        when(listenerMock.acceptClient()).thenReturn(clientMock);
        ThrowingConfigureRunner runner = spy(new ThrowingConfigureRunner(listenerMock, executorMock));
        RunnerThread runnerThread = new RunnerThread(runner);
        runnerThread.start();
        runnerThread.interruptAndJoin(1000);
        verify(runner).addError(startsWith("listener: "));
        verify(runner).setRunning(true);
        verify(runner).setRunning(false);
        verify(listenerMock).close();
        verifyNoInteractions(executorMock, clientMock);
        assertFalse(runnerThread.isAlive());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void run_clientCloseThrowsIOExceptionAfterConfigureFalse() throws Exception {
        when(listenerMock.acceptClient()).thenReturn(clientMock);
        doThrow(new IOException("close-failure")).when(clientMock).close();
        TestRunner runner = spy(new TestRunner(listenerMock, executorMock, false));
        RunnerThread runnerThread = new RunnerThread(runner);
        runnerThread.start();
        runnerThread.interruptAndJoin(1000);
        // addError should have been logged before the IOException
        verify(runner).addError(contains(": connection dropped"));
        // IOException propagates out of the thread
        assertTrue(runnerThread.getUncaught() instanceof IOException);
        // shutdown code is NOT reached
        verify(runner, never()).setRunning(false);
        verify(listenerMock, never()).close();
    }

    /* --------------------------------------------------------------------- */
    @Test
    void run_listenerCloseThrowsIOExceptionDuringShutdown() throws Exception {
        when(listenerMock.acceptClient()).thenThrow(new InterruptedException());
        doThrow(new IOException("listener-close-failure")).when(listenerMock).close();
        TestRunner runner = spy(new TestRunner(listenerMock, executorMock, true));
        RunnerThread runnerThread = new RunnerThread(runner);
        runnerThread.start();
        runnerThread.interruptAndJoin(1000);
        // setRunning(false) and shutdown info should have been logged
        verify(runner).setRunning(false);
        verify(runner).addInfo(contains("shutting down"));
        // IOException propagates
        assertTrue(runnerThread.getUncaught() instanceof IOException);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void run_acceptClientReturnsNull() throws Exception {
        when(listenerMock.acceptClient()).thenReturn(null);
        TestRunner runner = spy(new TestRunner(listenerMock, executorMock, true));
        RunnerThread runnerThread = new RunnerThread(runner);
        runnerThread.start();
        runnerThread.interruptAndJoin(1000);
        verify(runner).addError(startsWith("listener: "));
        verify(runner).setRunning(true);
        verify(runner).setRunning(false);
        verify(listenerMock).close();
        verifyNoInteractions(executorMock);
        assertFalse(runnerThread.isAlive());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void run_verifyRunningFlagTransitions() throws Exception {
        when(listenerMock.acceptClient()).thenReturn(clientMock).thenThrow(new InterruptedException());
        TestRunner runner = spy(new TestRunner(listenerMock, executorMock, true));
        RunnerThread runnerThread = new RunnerThread(runner);
        runnerThread.start();
        Thread.sleep(50);
        runnerThread.interruptAndJoin(1000);
        InOrder inOrder = inOrder(runner);
        inOrder.verify(runner).setRunning(true);
        inOrder.verify(runner).addInfo(startsWith("listening on"));
        inOrder.verify(runner).setRunning(false);
        inOrder.verify(runner).addInfo(contains("shutting down"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void run_executorThrowsUncheckedRuntimeException() throws Exception {
        when(listenerMock.acceptClient()).thenReturn(clientMock);
        doThrow(new IllegalStateException("boom")).when(executorMock).execute(any(Runnable.class));
        TestRunner runner = spy(new TestRunner(listenerMock, executorMock, true));
        RunnerThread runnerThread = new RunnerThread(runner);
        runnerThread.start();
        runnerThread.interruptAndJoin(1000);
        verify(runner).addError(startsWith("listener: "));
        verify(runner).setRunning(true);
        verify(runner).setRunning(false);
        verify(listenerMock).close();
        verifyNoMoreInteractions(clientMock);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void run_clientCloseThrowsRuntimeExceptionAfterConfigureFalse() throws Exception {
        when(listenerMock.acceptClient()).thenReturn(clientMock);
        doThrow(new IllegalStateException("close-boom")).when(clientMock).close();
        TestRunner runner = spy(new TestRunner(listenerMock, executorMock, false));
        RunnerThread runnerThread = new RunnerThread(runner);
        runnerThread.start();
        runnerThread.interruptAndJoin(1000);
        verify(runner).addError(contains(": connection dropped"));
        assertTrue(runnerThread.getUncaught() instanceof IllegalStateException);
        // shutdown not reached
        verify(runner, never()).setRunning(false);
        verify(listenerMock, never()).close();
    }

    /* --------------------------------------------------------------------- */
    @Test
    void run_clientCloseThrowsRuntimeExceptionAfterRejectedExecution() throws Exception {
        when(listenerMock.acceptClient()).thenReturn(clientMock);
        doThrow(new RejectedExecutionException("rejected")).when(executorMock).execute(any(Runnable.class));
        doThrow(new IllegalStateException("close-boom")).when(clientMock).close();
        TestRunner runner = spy(new TestRunner(listenerMock, executorMock, true));
        RunnerThread runnerThread = new RunnerThread(runner);
        runnerThread.start();
        runnerThread.interruptAndJoin(1000);
        verify(runner).addError(contains(": connection dropped"));
        assertTrue(runnerThread.getUncaught() instanceof IllegalStateException);
        // after the RuntimeException the outer catch logs a listener error and then shuts down
        verify(runner).addError(startsWith("listener: "));
        verify(runner).setRunning(false);
        verify(listenerMock).close();
    }

    /* --------------------------------------------------------------------- */
    @Test
    void run_listenerCloseThrowsUncheckedRuntimeExceptionDuringShutdown() throws Exception {
        when(listenerMock.acceptClient()).thenThrow(new InterruptedException());
        doThrow(new IllegalStateException("close-boom")).when(listenerMock).close();
        TestRunner runner = spy(new TestRunner(listenerMock, executorMock, true));
        RunnerThread runnerThread = new RunnerThread(runner);
        runnerThread.start();
        runnerThread.interruptAndJoin(1000);
        verify(runner).setRunning(false);
        verify(runner).addInfo(contains("shutting down"));
        assertTrue(runnerThread.getUncaught() instanceof IllegalStateException);
    }
}