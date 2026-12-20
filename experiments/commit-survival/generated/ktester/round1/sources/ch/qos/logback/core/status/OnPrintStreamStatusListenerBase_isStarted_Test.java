package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.PrintStream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class OnPrintStreamStatusListenerBase_isStarted_Test {

    private TestListener listener;

    @Mock
    private PrintStream // Mockito will initialise this mock
    mockPrintStream;

    /**
     * Simple concrete implementation of the abstract base class for testing.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {

        private final PrintStream printStream;

        TestListener(PrintStream printStream) {
            this.printStream = printStream;
        }

        @Override
        protected PrintStream getPrintStream() {
            return this.printStream;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh listener instance before each test.
        listener = new TestListener(mockPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release references – not strictly required but keeps the test tidy.
        listener = null;
    }

    /**
     * Supplies test data for {@link #isStarted_StateTransitions(List, boolean, String)}.
     *
     * Each {@link Arguments} entry contains:
     * <ul>
     *   <li>A list of {@link Action} to perform on the listener.</li>
     *   <li>The expected result of {@code isStarted()} after the actions.</li>
     *   <li>A human‑readable description (used as the test name).</li>
     * </ul>
     */
//     private static Stream<Arguments> provideActionSequences() {
//         return Stream.of(// stop() without a prior start – should stay false
//         Arguments.of(List.of(Action.STOP), false, "Calling stop() on a listener that has never been started should leave isStarted() false."), // multiple start() calls – should stay true
//         Arguments.of(List.of(Action.START, Action.START), true, "Calling start() multiple times should keep isStarted() true (idempotent start)."), // multiple start() then stop() – should become false
//         Arguments.of(List.of(Action.START, Action.START, Action.STOP), false, "Calling stop() after multiple start() calls should reset isStarted() to false."), // stop() repeatedly when never started – still false
//         Arguments.of(List.of(Action.STOP, Action.STOP), false, "Calling stop() repeatedly on a listener that has never been started leaves isStarted() false (idempotent stop)."), // stop() twice after a single start – final false
//         Arguments.of(List.of(Action.START, Action.STOP, Action.STOP), false, "Calling stop() twice after a single start() keeps isStarted() false (idempotent stop after start)."), // start after stop – should become true again
//         Arguments.of(List.of(Action.STOP, Action.START), true, "Calling start() after a previous stop() re‑activates the listener; isStarted() should return true."), // start → stop → start – should be true
//         Arguments.of(List.of(Action.START, Action.STOP, Action.START), true, "Sequence start() → stop() → start() results in a started listener; isStarted() should be true."), // start → stop → start → stop – final false
//         Arguments.of(List.of(Action.START, Action.STOP, Action.START, Action.STOP), false, "Sequence start() → stop() → start() → stop() ends with the listener stopped; isStarted() should be false."), // start, start, stop, stop – final false
//         Arguments.of(List.of(Action.START, Action.START, Action.STOP, Action.STOP), false, "Multiple start() calls followed by multiple stop() calls should leave isStarted() false."));
//     }

    @Test
    void isStarted_ShouldReturnFalse_ByDefault() {
        // GIVEN – a freshly created listener (handled in @BeforeEach)
        // WHEN
        boolean started = listener.isStarted();
        // THEN
        assertFalse(started, "Listener should not be started before start() is called");
    }

    @Test
    void isStarted_ShouldReturnTrue_AfterStart() {
        // GIVEN – a freshly created listener (handled in @BeforeEach)
        // WHEN
        listener.start();
        // THEN
        assertTrue(listener.isStarted(), "Listener should be started after start() is invoked");
    }

    @Test
    void isStarted_ShouldReturnFalse_AfterStop() {
        // GIVEN
        // ensure it is started first
        listener.start();
        // WHEN
        listener.stop();
        // THEN
        assertFalse(listener.isStarted(), "Listener should not be started after stop() is invoked");
    }

    /**
     * Parameterized test that executes a sequence of {@code start()} / {@code stop()}
     * calls and asserts the final value returned by {@link OnPrintStreamStatusListenerBase#isStarted()}.
     *
     * The test data covers all scenarios described in the supplied JSON test cases,
     * including idempotent start/stop and various start‑stop‑start patterns.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideActionSequences")
//     void isStarted_StateTransitions(List<Action> actions, boolean expected, String description) {
        // GIVEN – a fresh listener (handled in @BeforeEach)
        // WHEN – execute the supplied action sequence
        actions.forEach(action -> {
            switch(action) {
                case START ->
                    listener.start();
                case STOP ->
                    listener.stop();
            }
        });
        // THEN – verify the final state matches expectation
        assertEquals(expected, listener.isStarted(), () -> "After actions %s, expected isStarted() to be %s. %s".formatted(actions, expected, description));
    }
}