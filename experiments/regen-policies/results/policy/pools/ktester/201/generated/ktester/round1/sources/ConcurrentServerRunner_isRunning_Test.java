package ch.qos.logback.core.net.server;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.Executor;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentServerRunner_isRunning_Test {

    @Mock
    ServerListener<DummyClient> // mocked dependency
    mockListener;

    // a simple synchronous executor – runs the task in the calling thread
    private final Executor directExecutor = Runnable::run;

    private InstrumentedConcurrentServerRunner runner;

    /**
     * Minimal {@link Client} implementation required only to satisfy the generic type
     * constraint of {@link ConcurrentServerRunner}. No behaviour is needed for the
     * {@code isRunning()} tests.
     */
    static class DummyClient implements Client {

        @Override
        public void close() {
            // no‑op
        }

        @Override
        public void run() {
            // no‑op – required because {@link Client} extends {@link Runnable}
        }
    }

    /**
     * Instrumented subclass that exposes {@code setRunning} for the test
     * and provides a trivial {@code configureClient} implementation.
     */
    static class InstrumentedConcurrentServerRunner extends ConcurrentServerRunner<DummyClient> {

        InstrumentedConcurrentServerRunner(ServerListener<DummyClient> listener, Executor executor) {
            super(listener, executor);
        }

        @Override
        protected boolean configureClient(DummyClient client) {
            // No special configuration required for the tests
            return true;
        }

        @Override
        protected void setRunning(boolean running) {
            // Directly delegate to the superclass implementation – this method is
            // protected in the base class, so exposing it here allows the test to
            // manipulate the internal state without reflection.
            super.setRunning(running);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh runner before each test
        runner = new InstrumentedConcurrentServerRunner(mockListener, directExecutor);
    }

    /**
     * Provides toggle sequences and the expected final {@code isRunning()} value.
     *
     * <p>First case: true → false → true  → expected true
     * <p>Second case: true → false         → expected false
     */
    private static Stream<Arguments> toggleProvider() {
        return Stream.of(Arguments.of(new boolean[] { true, false, true }, true), Arguments.of(new boolean[] { true, false }, false));
    }

    @Test
    void initialStateShouldBeNotRunning() {
        // testIsRunningInitialState
        assertFalse(runner.isRunning(), "A newly created ConcurrentServerRunner must report not running");
    }

    @Test
    void setRunningTrueShouldMakeIsRunningReturnTrue() {
        // testIsRunningAfterSetTrue
        runner.setRunning(true);
        assertTrue(runner.isRunning(), "After setting running to true, isRunning() must return true");
    }

    @Test
    void setRunningFalseShouldMakeIsRunningReturnFalse() {
        // testIsRunningAfterSetFalse
        // first set to true to ensure the transition is exercised
        runner.setRunning(true);
        assertTrue(runner.isRunning(), "Pre‑condition failed – runner should be running");
        runner.setRunning(false);
        assertFalse(runner.isRunning(), "After setting running to false, isRunning() must return false");
    }

    @ParameterizedTest(name = "{index}: toggle sequence {0} => expected {1}")
    @MethodSource("toggleProvider")
    void toggleRunningMultipleTimes(boolean[] toggles, boolean expected) {
        // Apply each toggle in order
        for (boolean value : toggles) {
            runner.setRunning(value);
        }
        // Verify the final state matches the expectation
        assertEquals(expected, runner.isRunning(), () -> String.format("After toggles %s, expected isRunning()=%s", java.util.Arrays.toString(toggles), expected));
    }
}
