package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.io.PrintStream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import java.util.List;
import java.util.Arrays;
import java.util.function.Consumer;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class OnPrintStreamStatusListenerBase_isStarted_Test {

    /**
     * The listener instance under test.
     */
    private OnPrintStreamStatusListenerBase listener;

    /**
     * Mocked PrintStream required by the abstract method.
     */
    @Mock
    private PrintStream mockPrintStream;

    /**
     * Simple concrete implementation used only for testing.
     */
    private static class TestPrintStreamStatusListener extends OnPrintStreamStatusListenerBase {

        private final PrintStream ps;

        TestPrintStreamStatusListener(PrintStream ps) {
            this.ps = ps;
        }

        @Override
        protected PrintStream getPrintStream() {
            return ps;
        }
    }

    /**
     * Initializes Mockito annotations before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        MockitoAnnotations.openMocks(this);
        // Create a fresh listener for every test method.
        listener = new TestPrintStreamStatusListener(mockPrintStream);
    }

    /**
     * Clears references after each test.
     */
    @AfterEach
    void teardownAfterEach() {
        listener = null;
        mockPrintStream = null;
    }

    /**
     * Supplies a stream of arguments for the {@code isStarted_behavior} parameterized test.
     * Each argument consists of:
     * <ul>
     *   <li>a description (used as the test name),</li>
     *   <li>a list of actions to perform on the listener,</li>
     *   <lithe expected boolean result of {@code isStarted()} after the actions.</li>
     * </ul>
     */
    private static Stream<Arguments> isStartedBehaviorProvider() {
        // Helper lambdas to avoid repetition
        Consumer<OnPrintStreamStatusListenerBase> start = OnPrintStreamStatusListenerBase::start;
        Consumer<OnPrintStreamStatusListenerBase> stop = OnPrintStreamStatusListenerBase::stop;
        Consumer<OnPrintStreamStatusListenerBase> setResetResistant = l -> l.setResetResistant(true);
        Consumer<OnPrintStreamStatusListenerBase> setPrefix = l -> l.setPrefix("test-prefix");
        Consumer<OnPrintStreamStatusListenerBase> setRetrospective = l -> l.setRetrospective(12345L);
        return Stream.of(// ---- Group: isStarted method behavior ----
        arguments("Default – never started", List.of(), false), arguments("After start()", List.of(start), true), arguments("start() then stop()", List.of(start, stop), false), arguments("Multiple start() calls", List.of(start, start, start), true), arguments("stop() without prior start()", List.of(stop), false), // ---- Group: isStarted additional state transitions ----
        arguments("start(), stop(), start()", List.of(start, stop, start), true), arguments("stop() (no start), start(), stop()", List.of(stop, start, stop), false), arguments("start(), stop(), stop()", List.of(start, stop, stop), false), arguments("start() then setResetResistant(true)", List.of(start, setResetResistant), true), arguments("start() then setPrefix(\"test-prefix\")", List.of(start, setPrefix), true), arguments("start() then setRetrospective(12345L)", List.of(start, setRetrospective), true), arguments("stop() twice on never‑started listener", List.of(stop, stop), false), arguments("start(), stop(), stop(), start()", List.of(start, stop, stop, start), true));
    }

    /**
     * The listener should report not started immediately after construction.
     */
    @Test
    void isStarted_returnsFalseByDefault() {
        assertFalse(listener.isStarted(), "A newly constructed listener must not be started");
    }

    /**
     * After invoking {@code start()}, {@code isStarted()} must return true.
     */
    @Test
    void start_setsIsStartedTrue() {
        listener.start();
        assertTrue(listener.isStarted(), "Listener should report started after start() is called");
    }

    /**
     * After a start followed by a stop, {@code isStarted()} must return false.
     */
    @Test
    void stop_resetsIsStartedToFalse() {
        // ensure it is started first
        listener.start();
        listener.stop();
        assertFalse(listener.isStarted(), "Listener should report not started after stop() is called");
    }

    /**
     * Calling stop() without a prior start() must leave the listener not started.
     */
    @Test
    void stop_withoutStart_keepsIsStartedFalse() {
        listener.stop();
        assertFalse(listener.isStarted(), "Listener should remain not started when stop() is called without a prior start()");
    }

    /**
     * Executes a sequence of actions on the listener and asserts the final {@code isStarted()}
     * state matches the expected value.
     *
     * @param description textual description of the scenario (used only for readability)
     * @param actions     list of {@link Consumer} actions to apply to the listener
     * @param expected    expected result of {@code listener.isStarted()} after actions
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("isStartedBehaviorProvider")
    void isStarted_behavior(String description, List<Consumer<OnPrintStreamStatusListenerBase>> actions, boolean expected) {
        // Apply the supplied actions in order
        actions.forEach(action -> action.accept(listener));
        // Verify the final state
        assertEquals(expected, listener.isStarted(), () -> "Unexpected isStarted() result for scenario: " + description);
    }
}