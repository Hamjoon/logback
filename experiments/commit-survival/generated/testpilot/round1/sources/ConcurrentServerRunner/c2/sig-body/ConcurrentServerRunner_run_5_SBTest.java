package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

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

    /**
     * Dummy listener that mimics the behaviour of a real listener.
     * The first call to {@code acceptClient()} returns a client object,
     * subsequent calls block indefinitely (simulating a waiting accept call).
     */
    private static class DummyListener {
        private final Object client;
        private boolean firstCall = true;

        DummyListener(Object client) {
            this.client = client;
        }

        /** Called by {@code ConcurrentServerRunner#run()} */
        public Object acceptClient() throws InterruptedException {
            if (firstCall) {
                firstCall = false;
                return client;
            }
            // block until the thread is interrupted
            Thread.sleep(Long.MAX_VALUE);
            return null; // never reached
        }

        /** Called by {@code ConcurrentServerRunner#run()} on shutdown */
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
        final Object dummyClient = new Object();

        // mock executor – we only need to verify that execute() is invoked once
        ExecutorService mockExecutor = Mockito.mock(ExecutorService.class);
        // make execute() run the runnable immediately (so no background thread is needed)
        Mockito.doAnswer(invocation -> {
            Runnable r = invocation.getArgument(0);
            r.run();
            return null;
        }).when(mockExecutor).execute(any(Runnable.class));

        // concrete runner with the minimal abstract implementation
        ConcurrentServerRunner<Object> runner = new ConcurrentServerRunner<Object>() {
            @Override
            protected boolean configureClient(Object client) {
                // accept the client – the test focuses on the run loop, not on configuration
                return true;
            }

            // suppress noisy logging in the base class
            @Override
            public void addInfo(String msg) { /* no‑op */ }

            @Override
            public void addError(String msg) { /* no‑op */ }
        };

        // inject the dummy listener and the mocked executor via reflection
        Field listenerField = ConcurrentServerRunner.class.getDeclaredField("listener");
        listenerField.setAccessible(true);
        listenerField.set(runner, new DummyListener(dummyClient));

        Field executorField = ConcurrentServerRunner.class.getDeclaredField("executor");
        executorField.setAccessible(true);
        executorField.set(runner, mockExecutor);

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

        // optionally, verify that the runner has cleared its running flag
        Field runningField = ConcurrentServerRunner.class.getDeclaredField("running");
        runningField.setAccessible(true);
        boolean running = (boolean) runningField.get(runner);
        assertFalse("Runner should have cleared the running flag after shutdown", running);
    }
}
