package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.InOrder;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the {@link ConcurrentServerRunner#run()} method.
 */
public class ConcurrentServerRunner_run_5_SBDTest {

    /**
     * A thin concrete subclass that exposes the internal state of
     * {@link ConcurrentServerRunner} and allows injection of mocked collaborators.
     */
    private static class TestConcurrentServerRunner extends ConcurrentServerRunner<Object> {

        private final Listener<Object> listener;
        private final ExecutorService executor;
        private final List<String> infos = new ArrayList<>();
        private final List<String> errors = new ArrayList<>();
        private boolean runningFlag = false;

        TestConcurrentServerRunner(Listener<Object> listener, ExecutorService executor) {
            this.listener = listener;
            this.executor = executor;
        }

        // ---------------------------------------------------------------------
        // Overrides to expose / capture behaviour
        // ---------------------------------------------------------------------

        @Override
        protected void setRunning(boolean running) {
            this.runningFlag = running;
        }

        @Override
        protected boolean configureClient(Object client) {
            // For the purpose of this test we always accept the client.
            return true;
        }

        @Override
        protected void addInfo(String msg) {
            infos.add(msg);
        }

        @Override
        protected void addError(String msg) {
            errors.add(msg);
        }

        // ---------------------------------------------------------------------
        // Accessors used by the test
        // ---------------------------------------------------------------------

        boolean isRunning() {
            return runningFlag;
        }

        List<String> getInfos() {
            return infos;
        }

        List<String> getErrors() {
            return errors;
        }

        // ---------------------------------------------------------------------
        // Provide the collaborators to the superclass
        // ---------------------------------------------------------------------

        @Override
        protected Listener<Object> getListener() {
            return listener;
        }

        @Override
        protected ExecutorService getExecutor() {
            return executor;
        }
    }

    /**
     * Verifies that {@code run()}:
     * <ul>
     *   <li>sets the running flag correctly,</li>
     *   <li>logs the expected informational messages,</li>
     *   <li>accepts a client, configures it, and hands it to the executor,</li>
     *   <li>does not close the client when execution succeeds, and</li>
     *   <li>shuts down cleanly when an {@link InterruptedException} is thrown.</li>
     * </ul>
     */
    @Test
    public void testRun() throws Exception {
        // ----- mocks ---------------------------------------------------------
        @SuppressWarnings("unchecked")
        Listener<Object> mockListener = mock(Listener.class);
        ExecutorService mockExecutor = mock(ExecutorService.class);
        Object mockClient = mock(Object.class);

        // First call to acceptClient returns a client, second call throws
        // InterruptedException to break the loop.
        when(mockListener.acceptClient())
                .thenReturn(mockClient)               // first iteration
                .thenThrow(new InterruptedException()); // cause exit

        // ----- runner --------------------------------------------------------
        TestConcurrentServerRunner runner = new TestConcurrentServerRunner(mockListener, mockExecutor);

        // Run the method under test (in the same thread – the InterruptedException
        // will cause the loop to terminate).
        runner.run();

        // ----- assertions ----------------------------------------------------
        // 1. Running flag must be false after termination.
        assertFalse("Runner should not be running after run() returns", runner.isRunning());

        // 2. Expected info messages.
        List<String> infos = runner.getInfos();
        assertEquals("Two info messages expected (start + shutdown)", 2, infos.size());
        assertTrue("First info should contain listener description",
                infos.get(0).contains("listening on " + mockListener));
        assertEquals("Second info should be shutdown message", "shutting down", infos.get(1));

        // 3. No error messages should have been logged.
        assertTrue("No error messages expected", runner.getErrors().isEmpty());

        // 4. Executor should have been asked to execute exactly one task.
        verify(mockExecutor, times(1)).execute(any(Runnable.class));

        // 5. Client should NOT have been closed (successful hand‑off).
        verify(mockClient, never()).close();

        // 6. Listener must be closed at the end.
        verify(mockListener, times(1)).close();

        // 7. Verify ordering: setRunning(true) → addInfo(start) → execute → setRunning(false) → addInfo(shutdown) → close
        InOrder inOrder = inOrder(runner, mockExecutor, mockListener);
        // The runner itself records setRunning via the overridden method.
        // We cannot directly verify the call order on the runner, but we can
        // assert that the executor was used after the first info message.
        // The following checks the relative order of the executor and listener close.
        inOrder.verify(mockExecutor).execute(any(Runnable.class));
        inOrder.verify(mockListener).close();
    }
}
