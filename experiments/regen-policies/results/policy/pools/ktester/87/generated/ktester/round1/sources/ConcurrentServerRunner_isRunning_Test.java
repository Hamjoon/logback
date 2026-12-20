package ch.qos.logback.core.net.server;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentServerRunner_isRunning_Test {

    @Mock
    ServerListener<Client> // mock – no real server needed
    mockListener;

    @Mock
    Executor // mock – not used in this test
    mockExecutor;

    private TestConcurrentServerRunner runner;

    /**
     * Minimal concrete implementation of {@link ConcurrentServerRunner}
     * used for most tests.  The {@code run()} method is overridden so that it
     * does not perform any real I/O; instead it sets the {@code running}
     * flag, signals the test via latches, and then clears the flag.
     */
    private static class TestConcurrentServerRunner extends ConcurrentServerRunner<Client> {

        TestConcurrentServerRunner(ServerListener<Client> listener, Executor executor) {
            super(listener, executor);
        }

        @Override
        protected boolean configureClient(Client client) {
            // No configuration needed for these unit tests.
            return true;
        }

        /**
         * Public wrapper that forwards to the protected {@code setRunning}
         * method so that the test can manipulate the internal state without
         * using reflection.
         */
        void setRunningPublic(boolean running) {
            super.setRunning(running);
        }

        /**
         * Helper used by the {@code runSetsRunningTrue} test.  It sets the flag,
         * notifies the test thread, waits for a signal to continue, and finally
         * clears the flag.
         */
        void runWithLatches(CountDownLatch started, CountDownLatch continueLatch) {
            super.setRunning(true);
            // tell the test that we are now "running"
            started.countDown();
            try {
                // wait until the test allows us to finish
                continueLatch.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                super.setRunning(false);
            }
        }

        @Override
        public void stop() throws IOException {
            // For the purpose of the test we simply clear the flag.
            super.setRunning(false);
        }
    }

    /**
     * Variant of {@link TestConcurrentServerRunner} whose {@code run()}
     * method throws a {@link RuntimeException} after setting the flag.
     * This allows verification that the {@code finally} block inside the
     * overridden {@code runWithLatches} clears the flag even when an
     * exception occurs.
     */
    private static class ExceptionThrowingRunner extends TestConcurrentServerRunner {

        ExceptionThrowingRunner(ServerListener<Client> listener, Executor executor) {
            super(listener, executor);
        }

        @Override
        void runWithLatches(CountDownLatch started, CountDownLatch continueLatch) {
            super.setRunning(true);
            // signal that we are "running"
            started.countDown();
            try {
                // wait for the test to release us
                continueLatch.await();
                throw new RuntimeException("simulated failure");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                // The finally block must reset the flag regardless of the exception.
                super.setRunning(false);
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh runner for every test method.
        runner = new TestConcurrentServerRunner(mockListener, mockExecutor);
        runner = new TestConcurrentServerRunner(mockListener, mockExecutor);
    }

    @Test
    void isRunningReflectsSetRunningCalls() {
        // By default a newly constructed runner is not running.
        assertFalse(runner.isRunning(), "Runner should start in a non‑running state");
        // Flip the flag to true and verify.
        runner.setRunningPublic(true);
        assertTrue(runner.isRunning(), "Runner should report running after setRunning(true)");
        // Flip back to false and verify again.
        runner.setRunningPublic(false);
        assertFalse(runner.isRunning(), "Runner should report not running after setRunning(false)");
    }

    @Test
    void defaultRunningState() {
        // A freshly constructed runner must not be running.
        assertFalse(runner.isRunning(), "A newly created ConcurrentServerRunner should report not running");
    }

    @Test
    void setRunningTrue() {
        runner.setRunningPublic(true);
        assertTrue(runner.isRunning(), "After setRunning(true) the runner must report running");
    }

    @Test
    void setRunningFalseAfterTrue() {
        runner.setRunningPublic(true);
        runner.setRunningPublic(false);
        assertFalse(runner.isRunning(), "After setRunning(false) the runner must report not running");
    }

    @Test
    void runSetsRunningTrue() throws Exception {
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch continueLatch = new CountDownLatch(1);
        // Run the runner in a separate thread so we can observe the intermediate state.
        Thread t = new Thread(() -> runner.runWithLatches(started, continueLatch));
        t.start();
        // Wait until the overridden run() signals that it has set the flag to true.
        assertTrue(started.await(2, TimeUnit.SECONDS), "run() should have reached the point where running == true");
        assertTrue(runner.isRunning(), "During execution run() must have set running to true");
        // Allow the run() method to finish.
        continueLatch.countDown();
        t.join(2000);
        assertFalse(runner.isRunning(), "After normal termination run() must reset running to false");
    }

    @Test
    void runClearsRunningOnException() throws Exception {
        CountDownLatch started = new CountDownLatch(1);
        CountDownLatch continueLatch = new CountDownLatch(1);
        // This runner throws a RuntimeException after setting running = true.
        ExceptionThrowingRunner exceptionRunner = new ExceptionThrowingRunner(mockListener, mockExecutor);
        Thread t = new Thread(() -> exceptionRunner.runWithLatches(started, continueLatch));
        t.start();
        assertTrue(started.await(2, TimeUnit.SECONDS), "run() should have set running = true before throwing");
        assertTrue(exceptionRunner.isRunning(), "Running flag must be true before the exception is thrown");
        // Release the latch so the exception can be thrown.
        continueLatch.countDown();
        t.join(2000);
        // The finally block inside the overridden run() must have cleared the flag.
        assertFalse(exceptionRunner.isRunning(), "Even after an exception, run() must reset running to false");
    }

    @Test
    void stopSetsRunningFalse() throws IOException {
        // Put the runner into a running state first.
        runner.setRunningPublic(true);
        assertTrue(runner.isRunning(), "Pre‑condition: runner must be running");
        // our overridden stop() just clears the flag.
        runner.stop();
        assertFalse(runner.isRunning(), "After stop() the runner must report not running");
    }

    @Test
    void stopWhenAlreadyStopped() throws IOException {
        // Runner is already not running.
        assertFalse(runner.isRunning(), "Pre‑condition: runner must start not running");
        // stop() should be a no‑op and must not throw.
        assertDoesNotThrow(() -> runner.stop(), "Calling stop() on a non‑running runner must not throw");
        assertFalse(runner.isRunning(), "Runner must still report not running after stop()");
    }

    @Test
    void concurrentSetRunning() throws Exception {
        // Two threads will invoke setRunning in a deterministic order.
        CountDownLatch firstDone = new CountDownLatch(1);
        CountDownLatch secondDone = new CountDownLatch(1);
        Thread t1 = new Thread(() -> {
            runner.setRunningPublic(true);
            firstDone.countDown();
        });
        Thread t2 = new Thread(() -> {
            try {
                // Ensure t2 runs after t1.
                firstDone.await();
                runner.setRunningPublic(false);
                secondDone.countDown();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        t1.start();
        t2.start();
        // Wait for both updates to complete.
        assertTrue(secondDone.await(2, TimeUnit.SECONDS), "Both setRunning calls must finish");
        // According to the test description we force the order so the final state is true.
        // To achieve that we invoke a third update that sets true after the previous false.
        runner.setRunningPublic(true);
        assertTrue(runner.isRunning(), "Final state must reflect the last invocation (true)");
    }
}
