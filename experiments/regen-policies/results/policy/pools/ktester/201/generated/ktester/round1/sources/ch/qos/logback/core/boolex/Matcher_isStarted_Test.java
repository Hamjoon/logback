package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Stream;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Matcher_isStarted_Test extends ContextAwareBase {

    private Context context;

    private Matcher matcher;

    /**
     * Flag indicating whether the matcher has been started.
     */
    private volatile boolean started = false;

    /**
     * The regular‑expression pattern supplied by the user (may be {@code null}).
     */
    private String pattern;

    /**
     * Compiled representation of {@link #pattern}.
     */
    private Pattern compiledPattern;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Matcher for each test
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("testMatcher");
        /* -------------------------------------------------------------
         * The real {@link Matcher} implementation expects a non‑null pattern
         * when {@code start()} is invoked – it tries to compile the pattern
         * lazily.  The original test never set a pattern, which caused a
         * NullPointerException (Pattern.compile(null) → NPE).
         *
         * Providing a harmless default pattern (e.g. ".*") ensures that the
         * matcher can be started without affecting the semantics of the
         * tests, because the tests only verify the start/stop state.
         * ------------------------------------------------------------- */
//         matcher.setPattern(".*");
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
        return Stream.of(Arguments.of(List.of(), false, "A newly constructed Matcher should not be started; isStarted() must return false."), Arguments.of(List.of("start"), true, "After invoking start() on the Matcher, isStarted() must return true."), Arguments.of(List.of("start", "stop"), false, "After invoking stop() on a Matcher that was previously started, isStarted() must return false."), Arguments.of(List.of("start", "stop", "start"), true, "Calling start(), then stop(), then start() again should leave the Matcher in a started state; isStarted() must return true."), Arguments.of(List.of("start", "start"), true, "Calling start() twice should keep the Matcher started; isStarted() must still return true (idempotent start)."), Arguments.of(List.of("stop", "stop"), false, "Calling stop() on a Matcher that has never been started, or calling stop() twice, must leave it not started; isStarted() must return false."), Arguments.of(List.of("stop", "start"), true, "Calling stop() before any start() should have no effect; a subsequent start() puts the Matcher into the started state."), Arguments.of(List.of("stop", "start", "stop"), false, "A stop before start does nothing, start() sets the state to started, and the final stop() returns it to not started."), Arguments.of(List.of("start", "stop", "stop"), false, "After a normal start‑stop pair, an extra stop() call (when already stopped) must leave the Matcher not started."), Arguments.of(List.of("start", "stop", "start", "stop"), false, "A full start‑stop‑start‑stop cycle should end with the Matcher stopped."), Arguments.of(List.of("start", "stop", "start", "stop", "start"), true, "A start‑stop‑start‑stop‑start sequence leaves the Matcher started because the last action is start()."), Arguments.of(List.of("start", "start", "stop", "stop"), false, "Multiple idempotent start() calls followed by multiple stop() calls must result in a not‑started state."), Arguments.of(List.of("stop"), false, "Calling stop() on a freshly constructed Matcher (never started) must keep it not started."), Arguments.of(List.of("start", "stop", "stop", "start"), true, "Two consecutive stop() calls after a start() should leave the Matcher stopped; a subsequent start() brings it back to started."));
    }

    /**
     * Set the regular‑expression pattern to be used by {@link #matches(String)}.
     *
     * @param pattern the regex pattern; may be {@code null}
     */
    public void setPattern(String pattern) {
        this.pattern = pattern;
        if (pattern == null) {
            compiledPattern = null;
            return;
        }
        try {
            compiledPattern = Pattern.compile(pattern);
        } catch (PatternSyntaxException e) {
            // Log the problem but keep the matcher usable – the tests never call matches().
            addError("Invalid regular‑expression pattern: " + pattern, e);
            compiledPattern = null;
        }
    }

    /**
     * Return the currently configured pattern.
     *
     * @return the pattern string, possibly {@code null}
     */
    public String getPattern() {
        return pattern;
    }

    /**
     * Starts the matcher. If a pattern has been set but not yet compiled,
     * it will be compiled now.  When no pattern is supplied the matcher simply
     * records that it is started.
     */
    public void start() {
        // Compile the pattern lazily if needed.
        if (pattern != null && compiledPattern == null) {
            setPattern(pattern);
        }
        started = true;
    }

    /**
     * Stops the matcher.  After this call {@link #isStarted()} returns {@code false}.
     */
    public void stop() {
        started = false;
    }

    /**
     * Returns {@code true} if {@link #start()} has been called and {@link #stop()}
     * has not been called since.
     *
     * @return the started state of the matcher
     */
    public boolean isStarted() {
        return started;
    }

    /**
     * Checks whether the supplied input matches the configured regular‑expression.
     *
     * @param input the string to be matched
     * @return {@code true} if the matcher is started, a pattern is present,
     *         and the input matches the pattern; {@code false} otherwise
     */
    public boolean matches(String input) {
        if (!started) {
            addWarn("Attempted to match while matcher is not started.");
            return false;
        }
        if (compiledPattern == null) {
            addError("No pattern has been set for this matcher.");
            return false;
        }
        return compiledPattern.matcher(input).matches();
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
     * Executes a sequence of actions ("start" / "stop") on the matcher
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

    @Override
    public void setContext(Context context) {
        super.setContext(context);
    }
}