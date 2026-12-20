package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import java.util.List;
import java.util.Arrays;

@ExtendWith(MockitoExtension.class)
class Matcher_isStarted_Test {

    private Context context;

    private Matcher matcher;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Matcher for each test
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("testMatcher");
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release references – helps GC and mirrors the original test style
        matcher = null;
        context = null;
    }

    /**
     * Supplies all action‑sequence test cases extracted from the JSON document.
     *
     * Each {@link Arguments} consists of:
     *   1. {@code List<String>} actions
     *   2. {@code Boolean} expected result of {@code isStarted()}
     *   3. {@code String} description (for the parameterised test name)
     */
    private static Stream<Arguments> provideActionSequences() {
        return Stream.of(// ----- basic behavior group -----
        Arguments.of(List.of(), false, "A newly constructed Matcher should not be started; isStarted() must return false."), Arguments.of(List.of("start"), true, "After invoking start() on the Matcher, isStarted() must return true."), Arguments.of(List.of("start", "stop"), false, "After invoking stop() on a Matcher that was previously started, isStarted() must return false."), Arguments.of(List.of("start", "stop", "start"), true, "Calling start(), then stop(), then start() again should leave the Matcher in a started state; isStarted() must return true."), Arguments.of(List.of("start", "start"), true, "Calling start() twice should keep the Matcher started; isStarted() must still return true (idempotent start)."), Arguments.of(List.of("stop", "stop"), false, "Calling stop() on a Matcher that has never been started, or calling stop() twice, must leave it not started; isStarted() must return false."), // ----- additional sequences group -----
        Arguments.of(List.of("stop", "start"), true, "Calling stop() before any start() should have no effect; a subsequent start() puts the Matcher into the started state."), Arguments.of(List.of("stop", "start", "stop"), false, "A stop before start does nothing, start() sets the state to started, and the final stop() returns it to not started."), Arguments.of(List.of("start", "stop", "stop"), false, "After a normal start‑stop pair, an extra stop() call (when already stopped) must leave the Matcher not started."), Arguments.of(List.of("start", "stop", "start", "stop"), false, "A full start‑stop‑start‑stop cycle should end with the Matcher stopped."), Arguments.of(List.of("start", "stop", "start", "stop", "start"), true, "A start‑stop‑start‑stop‑start sequence leaves the Matcher started because the last action is start()."), Arguments.of(List.of("start", "start", "stop", "stop"), false, "Multiple idempotent start() calls followed by multiple stop() calls must result in a not‑started state."), Arguments.of(List.of("stop"), false, "Calling stop() on a freshly constructed Matcher (never started) must keep it not started."), Arguments.of(List.of("start", "stop", "stop", "start"), true, "Two consecutive stop() calls after a start() should leave the Matcher stopped; a subsequent start() brings it back to started."));
    }

    @Test
    void isStarted_ShouldReturnFalse_ByDefault() {
        // Given – matcher is freshly created (setup performed in @BeforeEach)
        // When
        boolean started = matcher.isStarted();
        // Then
        assertFalse(started, "Matcher should not be started before start() is invoked");
    }

    @Test
    void isStarted_ShouldReturnTrue_AfterStart() {
        // Given
        matcher.start();
        // When
        boolean started = matcher.isStarted();
        // Then
        assertTrue(started, "Matcher should report started after start() is invoked");
    }

    @Test
    void isStarted_ShouldReturnFalse_AfterStop() {
        // Given
        matcher.start();
        matcher.stop();
        // When
        boolean started = matcher.isStarted();
        // Then
        assertFalse(started, "Matcher should report not started after stop() is invoked");
    }

    /**
     * Executes a sequence of actions (\"start\" / \"stop\") on the matcher
     * and asserts the final {@link Matcher#isStarted()} state.
     *
     * @param actions   ordered list of actions to perform
     * @param expected  the expected result of {@code isStarted()} after the actions
     * @param description textual description (used only for readability)
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideActionSequences")
    void isStarted_ShouldReflectActionSequence(List<String> actions, boolean expected, String description) {
        // Apply each action in order
        for (String action : actions) {
            switch(action) {
                case "start":
                    matcher.start();
                    break;
                case "stop":
                    matcher.stop();
                    break;
                default:
                    fail("Unsupported action: " + action);
            }
        }
        // Verify the final state matches the expectation
        assertEquals(expected, matcher.isStarted(), () -> "After actions " + actions + " expected isStarted() to be " + expected);
    }
}
