package ch.qos.logback.core.net.server;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConcurrentServerRunner_setRunning_Test {

    @Mock
    ServerListener<Client> // mock of the ServerListener dependency
    listenerMock;

    @Mock
    Executor // mock of the Executor dependency
    executorMock;

    // instance under test
    private TestRunner runner;

    /**
     * Minimal concrete implementation of {@link ConcurrentServerRunner}
     * that provides no‑op implementations for the abstract members.
     * It also exposes a public wrapper around the protected {@code setRunning}
     * method so that the test can call it directly.
     */
    private static class TestRunner extends ConcurrentServerRunner<Client> {

        TestRunner(ServerListener<Client> listener, Executor executor) {
            super(listener, executor);
        }

        @Override
        protected boolean configureClient(Client client) {
            // No configuration needed for these tests
            return true;
        }

        @Override
        public void accept(ClientVisitor<Client> visitor) {
            // No‑op – not needed for setRunning tests
        }

        @Override
        public void run() {
            // No‑op – not needed for setRunning tests
        }

        @Override
        public void stop() {
            // No‑op – not needed for setRunning tests
        }

        /**
         * Public wrapper that forwards to the protected {@code setRunning}
         * method of the superclass.
         *
         * @param running the desired running state
         */
        public void invokeSetRunning(boolean running) {
            super.setRunning(running);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh runner for each test to avoid state leakage.
        runner = new TestRunner(listenerMock, executorMock);
    }

    /**
     * Supplies sequences of boolean values together with the expected final
     * {@code isRunning()} result. Each sequence is applied in order to the same
     * {@link TestRunner} instance.
     */
    private static Stream<Arguments> runningSequences() {
        return Stream.of(// multiple true assignments – final state true
        Arguments.of(new boolean[] { true, true, true }, true, "multiple true assignments should keep running true"), // three false assignments – final state false
        Arguments.of(new boolean[] { false, false, false }, false, "multiple false assignments should keep running false"), // false then true – final state true
        Arguments.of(new boolean[] { false, true }, true, "toggle from false to true should end up true"), // true, false, true – final state true
        Arguments.of(new boolean[] { true, false, true }, true, "true → false → true should end up true"), // true, true, false, false – final state false
        Arguments.of(new boolean[] { true, true, false, false }, false, "consecutive true then false assignments should end up false"));
    }

    @Test
    void setRunning_true_updates_isRunning_to_true() {
        // Initially the runner should not be running.
        assertFalse(runner.isRunning(), "Runner should start in non‑running state");
        // Invoke the method under test.
        runner.invokeSetRunning(true);
        // Verify that the state changed.
        assertTrue(runner.isRunning(), "Runner should be running after setRunning(true)");
    }

    @Test
    void setRunning_false_updates_isRunning_to_false() {
        // Put the runner into a running state first.
        runner.invokeSetRunning(true);
        assertTrue(runner.isRunning(), "Pre‑condition failed: runner should be running");
        // Now set it to false.
        runner.invokeSetRunning(false);
        // Verify that the state is cleared.
        assertFalse(runner.isRunning(), "Runner should not be running after setRunning(false)");
    }

    @Test
    void setRunning_multiple_transitions_behave_correctly() {
        // Transition: false -> true -> false -> true
        runner.invokeSetRunning(true);
        assertTrue(runner.isRunning(), "Runner should be running after first true");
        runner.invokeSetRunning(false);
        assertFalse(runner.isRunning(), "Runner should be stopped after false");
        runner.invokeSetRunning(true);
        assertTrue(runner.isRunning(), "Runner should be running again after second true");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("runningSequences")
    void setRunning_sequence_behaviour(boolean[] values, boolean expected, String description) {
        // Apply each value in the supplied sequence.
        for (boolean v : values) {
            runner.invokeSetRunning(v);
        }
        // Verify the final state matches the expectation.
        assertEquals(expected, runner.isRunning(), () -> "After sequence " + java.util.Arrays.toString(values) + " expected isRunning()=" + expected);
    }

    @Test
    void setRunning_concurrentCalls_lastWriteWins() throws InterruptedException {
        // Use two latches to enforce a deterministic order:
        // thread1 (true) will wait until thread2 (false) has performed its write.
        CountDownLatch thread2Done = new CountDownLatch(1);
        CountDownLatch thread1Proceed = new CountDownLatch(1);
        Runnable taskTrue = () -> {
            try {
                // Wait until thread2 has written false
                thread2Done.await();
                // this should be the *last* write
                runner.invokeSetRunning(true);
                thread1Proceed.countDown();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };
        Runnable taskFalse = () -> {
            runner.invokeSetRunning(false);
            // signal thread1 it may continue
            thread2Done.countDown();
        };
        Thread t1 = new Thread(taskTrue, "setter-true");
        Thread t2 = new Thread(taskFalse, "setter-false");
        t1.start();
        t2.start();
        // Wait for both threads to finish
        thread1Proceed.await(2, TimeUnit.SECONDS);
        t1.join();
        t2.join();
        // No exception should have been thrown; the final state must be true
        // because we deliberately made the true‑write happen after the false‑write.
        assertTrue(runner.isRunning(), "When the true‑write occurs after the false‑write, isRunning() must be true");
    }

    @Test
    void setRunning_idempotent_calls_doNotCorruptState() {
        // Call true repeatedly
        for (int i = 0; i < 5; i++) {
            runner.invokeSetRunning(true);
            assertTrue(runner.isRunning(), "Runner must stay true after repeated true assignments");
        }
        // Call false repeatedly
        for (int i = 0; i < 5; i++) {
            runner.invokeSetRunning(false);
            assertFalse(runner.isRunning(), "Runner must stay false after repeated false assignments");
        }
    }
}