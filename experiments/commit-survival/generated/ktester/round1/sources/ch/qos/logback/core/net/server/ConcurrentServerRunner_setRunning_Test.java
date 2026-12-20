package ch.qos.logback.core.net.server;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.Executor;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentServerRunner_setRunning_Test {

    /**
     * Mocked listener – its behaviour is irrelevant for the {@code setRunning} tests.
     */
    @Mock
    ServerListener<Client> mockListener;

    /**
     * Simple direct executor that runs tasks in the calling thread.
     */
    private Executor directExecutor;

    /**
     * Instance of the concrete test runner.
     */
    private TestConcurrentServerRunner runner;

    static class SequenceCase {

        final List<Boolean> transitions;

        final boolean expectedFinalState;

        final String description;

        SequenceCase(List<Boolean> transitions, boolean expectedFinalState, String description) {
            this.transitions = transitions;
            this.expectedFinalState = expectedFinalState;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Minimal concrete subclass that:
     * <ul>
     *   <li>exposes the protected {@code setRunning} method via a public wrapper,</li>
     *   <li>provides a trivial implementation of {@code configureClient} (required by the abstract class),</li>
     *   <li>does not add any extra behaviour that could interfere with the test.</li>
     * </ul>
     */
    private static class TestConcurrentServerRunner extends ConcurrentServerRunner<Client> {

        TestConcurrentServerRunner(ServerListener<Client> listener, Executor executor) {
            super(listener, executor);
        }

        @Override
        protected boolean configureClient(Client client) {
            // No‑op configuration for testing purposes.
            return true;
        }

        /**
         * Public wrapper that simply forwards to the protected method in the superclass.
         */
        void exposeSetRunning(boolean running) {
            setRunning(running);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Direct executor that runs tasks synchronously in the calling thread.
        directExecutor = Runnable::run;
        // Create the runner with the mocked listener and the direct executor.
        runner = new TestConcurrentServerRunner(mockListener, directExecutor);
    }

    private static Stream<SequenceCase> sequenceProvider() {
        return Stream.of(// true → false → true  => final true
        new SequenceCase(List.of(true, false, true), true, "Sequence true → false → true should end with running == true"), // false → true → false => final false
        new SequenceCase(List.of(false, true, false), false, "Sequence false → true → false should end with running == false"));
    }

    @Test
    void setRunning_toTrue_makesRunnerReportRunning() {
        // pre‑condition
        assertFalse(runner.isRunning(), "Runner should start in a non‑running state");
        // act
        runner.exposeSetRunning(true);
        // assert
        assertTrue(runner.isRunning(), "Runner must report running after setRunning(true)");
    }

    @Test
    void setRunning_toFalse_makesRunnerReportNotRunning() {
        // put the runner into a running state first
        runner.exposeSetRunning(true);
        assertTrue(runner.isRunning(), "Runner should be running before resetting to false");
        // act
        runner.exposeSetRunning(false);
        // assert
        assertFalse(runner.isRunning(), "Runner must report not running after setRunning(false)");
    }

    @Test
    void initialState_isNotRunning() {
        // No invocation of setRunning yet.
        assertFalse(runner.isRunning(), "A newly constructed runner must be non‑running");
    }

    @Test
    void setRunning_falseWhenAlreadyFalse_isIdempotent() {
        // Ensure we start from false
        assertFalse(runner.isRunning());
        // act
        runner.exposeSetRunning(false);
        // second call – should be a no‑op
        runner.exposeSetRunning(false);
        // assert
        assertFalse(runner.isRunning(), "Repeated setRunning(false) must keep the flag false");
    }

    @Test
    void setRunning_trueWhenAlreadyTrue_isIdempotent() {
        runner.exposeSetRunning(true);
        assertTrue(runner.isRunning());
        // second call – idempotent
        runner.exposeSetRunning(true);
        assertTrue(runner.isRunning(), "Repeated setRunning(true) must keep the flag true");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("sequenceProvider")
    void setRunning_multipleTransitions(SequenceCase testCase) {
        // Apply each transition in order
        for (boolean value : testCase.transitions) {
            runner.exposeSetRunning(value);
        }
        // Verify final state matches expectation
        assertEquals(testCase.expectedFinalState, runner.isRunning(), testCase.description);
    }

    @Test
    void setRunning_concurrentUpdates_noExceptionAndFinalStateFalse() throws Exception {
        // Thread A will set true, Thread B will set false after a tiny pause.
        Thread threadA = new Thread(() -> runner.exposeSetRunning(true), "setter-true");
        Thread threadB = new Thread(() -> {
            try {
                // Ensure B runs after A has set true
                TimeUnit.MILLISECONDS.sleep(10);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
            runner.exposeSetRunning(false);
        }, "setter-false");
        // Start both threads
        threadA.start();
        threadB.start();
        // Wait for both to finish – any exception would cause the test to fail
        threadA.join();
        threadB.join();
        // The last operation was setting false, so the runner must report not running.
        assertFalse(runner.isRunning(), "After concurrent setRunning(true) then setRunning(false), final state must be false");
    }
}
