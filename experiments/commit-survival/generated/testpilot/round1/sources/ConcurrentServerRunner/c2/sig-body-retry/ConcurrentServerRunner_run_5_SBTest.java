package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;

/**
 * Tests the {@link ConcurrentServerRunner#run()} method.
 *
 * The test creates a concrete anonymous subclass of {@code ConcurrentServerRunner},
 * injects a dummy listener that returns a single client and then blocks,
 * injects a mocked {@code ExecutorService} that records the {@code execute} call,
 * runs the runner in a separate thread, interrupts the thread to terminate the loop,
 * and finally verifies that the client was handed to the executor exactly once.
 */
public class ConcurrentServerRunner_run_5_SBTest {

    /** Minimal {@link Client} implementation used for the generic type parameter. */
    private static class DummyClient extends Client {
        private static final long serialVersionUID = 1L;
        // No additional behaviour required for the test.
    }

    /**
     * Dummy {@link ServerListener} that mimics the behaviour of a real listener.
     * The first call to {@code acceptClient()} returns a client object,
     * subsequent calls block indefinitely (simulating a waiting accept call).
     */
    private static class DummyListener implements ServerListener<DummyClient> {
        private final DummyClient client;
        private boolean firstCall = true;

        DummyListener(DummyClient client) {
            this.client = client;
        }

        /** Called by {@code ConcurrentServerRunner#run()} */
        @Override
        public DummyClient acceptClient() throws IOException {
            if (firstCall) {
                firstCall = false;
                return client;
            }
            // block until the thread is interrupted
            try {
                Thread.sleep(Long.MAX_VALUE);
            } catch (InterruptedException e) {
                // restore interrupt status and exit
                Thread.currentThread().interrupt();
            }
            return null; // never reached in normal test flow
        }

        /** Called by {@code ConcurrentServerRunner#run()} on shutdown */
        @Override
        public void close() {
            // no‑op for the test
        }

        @Override
        public String toString() {
            return "DummyListener";
        }
    }

    @Test
    public void testRun() throws Exception {
        // ----- arrange ---------------------------------------------------------

        // a dummy client object that will be returned by the listener
        final DummyClient dummyClient = new DummyClient();

        // mock executor – we only need to verify that execute() is invoked once
        ExecutorService mockExecutor = Mockito.mock(ExecutorService.class);
        // make execute() run the runnable immediately (so no background thread is needed)
        Mockito.doAnswer(invocation -> {
            Runnable r = invocation.getArgument(0);
            r.run();
            return null;
        }).when(mockExecutor).execute(any(Runnable.class));

        // concrete runner with the minimal abstract implementation
        ConcurrentServerRunner<DummyClient> runner = new ConcurrentServerRunner<DummyClient>(
                new DummyListener(dummyClient),   // listener
                mockExecutor) {                  // executor (Executor implements ExecutorService)

            @Override
            protected boolean configureClient(DummyClient client) {
                // accept the client – the test focuses on the run loop, not on configuration
                return true;
            }

            // suppress noisy logging in the base class
            @Override
            public void addInfo(String msg) { /* no‑op */ }

            @Override
            public void addError(String msg) { /* no‑op */ }
        };

        // ----- act -------------------------------------------------------------

        Thread runnerThread = new Thread(runner::run, "ConcurrentServerRunner-test-thread");
        runnerThread.start();

        // give the runner a little time to accept the client and hand it to the executor
        Thread.sleep(200);

        // interrupt the thread to break the while‑loop inside run()
        runnerThread.interrupt();
        runnerThread.join(1000); // wait for clean termination

        // ----- assert ----------------------------------------------------------

        // verify that the executor was asked to execute exactly one client wrapper
        Mockito.verify(mockExecutor, Mockito.times(1)).execute(any(Runnable.class));

        // verify that the runner has cleared its running flag
        Field runningField = ConcurrentServerRunner.class.getDeclaredField("running");
        runningField.setAccessible(true);
        boolean running = (boolean) runningField.get(runner);
        assertFalse("Runner should have cleared the running flag after shutdown", running);
    }
}
