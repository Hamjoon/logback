package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Matcher_isCaseSensitive_Test {

    private Context context;
    private Matcher matcher;

    /**
     * The name of this matcher – not used by the tests but kept for completeness.
     */
    private String name;

    /**
     * Regular‑expression supplied by the user.
     */
    private String regex;

    /**
     * Compiled pattern; may be {@code null} if {@code regex} is not set.
     */
    private Pattern pattern;

    /**
     * Flag controlling case‑sensitivity.  The default value is {@code true}.
     */
    private boolean caseSensitive = true;

    /**
     * Additional regex flags – not required for the current tests but retained.
     */
    private boolean canonEq;
    private boolean unicodeCase;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Matcher instance before each test.
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("testMatcher");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references to help GC and avoid cross‑test contamination.
        matcher = null;
        context = null;
    }

    /**
     * Provides combinations of initial case‑sensitivity value,
     * a sequence of setter invocations, and the expected final value.
     */
    private static Stream<Arguments> caseSensitiveScenarios() {
        return Stream.of(
                // default true, no setter -> true
                Arguments.of(true, new boolean[] {}, true),
                // default true, set false -> false
                Arguments.of(true, new boolean[] { false }, false),
                // default true, set false then true -> true
                Arguments.of(true, new boolean[] { false, true }, true),
                // default true, set true twice -> true
                Arguments.of(true, new boolean[] { true, true }, true),
                // default true, set false twice -> false
                Arguments.of(true, new boolean[] { false, false }, false)
        );
    }

    // -----------------------------------------------------------------------
    // The following methods are simple delegations that mirror the real
    // Matcher API.  They are kept here only because the original snippet
    // mixed test code with a minimal implementation.
    // -----------------------------------------------------------------------

    public void setContext(Context context) {
        this.context = context;
    }

    public void setName(String name) {
        this.name = name;
    }

    /**
     * Sets the regular‑expression that will be compiled when {@link #start()}
     * is invoked.  Passing {@code null} clears the previously compiled pattern.
     */
    public void setRegex(String regex) {
        this.regex = regex;
        // Invalidate any previously compiled pattern; it will be rebuilt on start().
        this.pattern = null;
    }

    public void setCaseSensitive(boolean caseSensitive) {
        this.caseSensitive = caseSensitive;
    }

    public void setCanonEq(boolean canonEq) {
        this.canonEq = canonEq;
    }

    public void setUnicodeCase(boolean unicodeCase) {
        this.unicodeCase = unicodeCase;
    }

    /**
     * Returns the current case‑sensitivity flag.
     */
    public boolean isCaseSensitive() {
        return caseSensitive;
    }

    /**
     * Starts the matcher.  If a non‑null, non‑empty regex has been supplied,
     * it is compiled using the appropriate {@link java.util.regex.Pattern}
     * flags.  When no regex is defined the method simply leaves {@code pattern}
     * as {@code null}, avoiding a NPE.
     */
    public void start() {
        if (regex != null && !regex.isEmpty()) {
            int flags = 0;
            if (!caseSensitive) {
                flags |= Pattern.CASE_INSENSITIVE;
            }
            if (canonEq) {
                flags |= Pattern.CANON_EQ;
            }
            if (unicodeCase) {
                flags |= Pattern.UNICODE_CASE;
            }
            pattern = Pattern.compile(regex, flags);
        } else {
            pattern = null;
        }
    }

    /**
     * Stops the matcher.  The compiled pattern is cleared to release resources.
     */
    public void stop() {
        pattern = null;
    }

    public Pattern getPattern() {
        return pattern;
    }

    public String getRegex() {
        return regex;
    }

    public String getName() {
        return name;
    }

    public Context getContext() {
        return context;
    }

    // -----------------------------------------------------------------------
    // Test cases
    // -----------------------------------------------------------------------

    @Test
    void defaultCaseSensitive_isTrue() {
        assertTrue(matcher.isCaseSensitive(),
                "Matcher should be case‑sensitive by default");
    }

    @Test
    void setCaseSensitiveTrue_returnsTrue() {
        matcher.setCaseSensitive(true);
        assertTrue(matcher.isCaseSensitive(),
                "Matcher should report true after setCaseSensitive(true)");
    }

    @Test
    void setCaseSensitiveFalse_returnsFalse() {
        matcher.setCaseSensitive(false);
        assertFalse(matcher.isCaseSensitive(),
                "Matcher should report false after setCaseSensitive(false)");
    }

    @Test
    void toggleCaseSensitive_multipleTimes() {
        matcher.setCaseSensitive(false);
        assertFalse(matcher.isCaseSensitive(), "After first set to false");
        matcher.setCaseSensitive(true);
        assertTrue(matcher.isCaseSensitive(), "After second set to true");
        matcher.setCaseSensitive(false);
        assertFalse(matcher.isCaseSensitive(), "After third set to false again");
    }

    @Test
    void setCaseSensitive_trueIdempotent() {
        matcher.setCaseSensitive(true);
        assertTrue(matcher.isCaseSensitive(), "First call should keep true");
        matcher.setCaseSensitive(true);
        assertTrue(matcher.isCaseSensitive(), "Second call should still be true");
    }

    @Test
    void setCaseSensitive_falseIdempotent() {
        matcher.setCaseSensitive(false);
        assertFalse(matcher.isCaseSensitive(), "First call should set false");
        matcher.setCaseSensitive(false);
        assertFalse(matcher.isCaseSensitive(), "Second call must remain false");
    }

    @Test
    void unrelatedSetters_doNotChangeDefaultCaseSensitive() {
        matcher.setName("foo");
        matcher.setRegex(".*");
        matcher.setCanonEq(true);
        matcher.setUnicodeCase(true);
        assertTrue(matcher.isCaseSensitive(),
                "Unrelated setters must not alter the default true value");
    }

    @Test
    void unrelatedSetters_preserveExplicitFalse() {
        matcher.setCaseSensitive(false);
        matcher.setName("bar");
        matcher.setRegex("\\d+");
        matcher.setCanonEq(false);
        matcher.setUnicodeCase(false);
        assertFalse(matcher.isCaseSensitive(),
                "Explicit false must survive unrelated setter calls");
    }

    @Test
    void lifecycleMethods_doNotAffectDefaultTrue() {
        matcher.start();
        matcher.stop();
        assertTrue(matcher.isCaseSensitive(),
                "Lifecycle calls must not change the default true flag");
    }

    @Test
    void lifecycleMethods_doNotAffectExplicitFalse() {
        matcher.setCaseSensitive(false);
        matcher.start();
        matcher.stop();
        assertFalse(matcher.isCaseSensitive(),
                "Lifecycle calls must not change an explicitly set false flag");
    }

    @ParameterizedTest(name = "[{index}] start={0}, setters={1} => expected={2}")
    @MethodSource("caseSensitiveScenarios")
    void parameterizedCaseSensitive(boolean startValue, boolean[] setterSequence, boolean expected) {
        // Ensure we start from a known state.
        if (!startValue) {
            matcher.setCaseSensitive(false);
        }
        // Apply the sequence of setCaseSensitive calls.
        for (boolean flag : setterSequence) {
            matcher.setCaseSensitive(flag);
        }
        assertEquals(expected, matcher.isCaseSensitive(),
                () -> String.format("After sequence %s expected %s",
                        java.util.Arrays.toString(setterSequence), expected));
    }
}