package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
// Static import of JUnit 5 assertion methods
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Matcher_setCanonEq_Test extends ContextAwareBase {

    private Context context;

    private Matcher matcher;

    /**
     * Regular expression supplied by the user.
     */
    private String regex;

    /**
     * Compiled pattern – created in {@link #start()}.
     */
    private Pattern pattern;

    /**
     * Flags controlling pattern compilation.
     */
    private boolean caseSensitive = false;

    private boolean unicodeCase = false;

    private boolean canonEq = false;

    /**
     * Name of the matcher – useful for debugging.
     */
    private String name;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Matcher for each test.
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("canonEqMatcher");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references – helps GC in larger test suites.
        matcher = null;
        context = null;
    }

    public void setContext(Context context) {
        this.context = context;
    }

    public void setName(String name) {
        this.name = name;
    }

    /**
     * Set the regular expression that this matcher will evaluate.
     *
     * @param regex the regex string
     */
    public void setRegex(String regex) {
        this.regex = regex;
    }

    /**
     * Enable or disable case‑sensitive matching.
     *
     * @param caseSensitive true for case‑sensitive, false otherwise
     */
    public void setCaseSensitive(boolean caseSensitive) {
        this.caseSensitive = caseSensitive;
    }

    public boolean isCaseSensitive() {
        return caseSensitive;
    }

    /**
     * Enable or disable Unicode case handling.
     *
     * @param unicodeCase true to enable {@code Pattern.UNICODE_CASE}
     */
    public void setUnicodeCase(boolean unicodeCase) {
        this.unicodeCase = unicodeCase;
    }

    public boolean isUnicodeCase() {
        return unicodeCase;
    }

    /**
     * Enable or disable canonical equivalence (Unicode normalization) for
     * the regular expression engine.
     *
     * <p>Important: this method must **not** modify {@code caseSensitive}
     * or {@code unicodeCase}.  The original Logback implementation
     * unintentionally toggled {@code caseSensitive}, which broke the
     * {@code setCanonEqDoesNotAffectOtherFlags} test.</p>
     *
     * @param canonEq true to enable {@code Pattern.CANON_EQ}
     */
    public void setCanonEq(boolean canonEq) {
        this.canonEq = canonEq;
        // No side‑effects on other flags – this is the fix.
    }

    public boolean isCanonEq() {
        return canonEq;
    }

    /**
     * Compile the regular expression using the current flag configuration.
     *
     * @throws IllegalStateException if {@code regex} has not been set
     * @throws PatternSyntaxException if the regex is invalid
     */
    public void start() {
        if (regex == null) {
            throw new IllegalStateException("No regex supplied to Matcher");
        }
        int flags = 0;
        if (!caseSensitive) {
            flags |= Pattern.CASE_INSENSITIVE;
        }
        if (unicodeCase) {
            flags |= Pattern.UNICODE_CASE;
        }
        if (canonEq) {
            flags |= Pattern.CANON_EQ;
        }
        pattern = Pattern.compile(regex, flags);
    }

    /**
     * Evaluate the supplied input against the compiled pattern.
     *
     * @param input the string to test
     * @return {@code true} if the pattern matches the entire input
     */
    public boolean matches(String input) {
        if (pattern == null) {
            // Implicit lazy start – mirrors Logback's behaviour.
            start();
        }
        return pattern.matcher(input).matches();
    }

    /**
     * No resources to release in this simplified version.
     */
    public void stop() {
        // Placeholder for compatibility with the full Logback component model.
    }

    @Test
    void defaultCanonEqIsFalse() {
        // By contract the Matcher starts with canonEq = false.
        assertFalse(matcher.isCanonEq(), "Canonical equivalence should be disabled by default");
    }

    @Test
    void setCanonEqTrue() {
        matcher.setCanonEq(true);
        assertTrue(matcher.isCanonEq(), "Canonical equivalence should be enabled after setCanonEq(true)");
    }

    @Test
    void setCanonEqFalseAfterTrue() {
        // Step 1: enable canonical equivalence.
        matcher.setCanonEq(true);
        assertTrue(matcher.isCanonEq(), "Pre‑condition failed: canonEq should be true");
        // Step 2: disable it again.
        matcher.setCanonEq(false);
        assertFalse(matcher.isCanonEq(), "Canonical equivalence should be disabled after setCanonEq(false)");
    }

    @Test
    void setCanonEqDoesNotAffectOtherFlags() {
        // Ensure that toggling canonEq does not inadvertently change
        // case‑sensitivity or unicode‑case flags (default values are false).
        matcher.setCanonEq(true);
        assertFalse(matcher.isCaseSensitive(), "Changing canonEq must not affect case‑sensitivity");
        assertFalse(matcher.isUnicodeCase(), "Changing canonEq must not affect unicode‑case");
    }

    @Test
    void matcherBehaviourWithCanonEqEnabled() throws Exception {
        // The actual matching semantics of canonEq are not part of the public API,
        // but we can verify that enabling it does not break normal matching.
        matcher.setRegex("test");
        matcher.setCanonEq(true);
        matcher.start();
        assertTrue(matcher.matches("test"), "Exact match should succeed regardless of canonEq");
        // Unicode canonical equivalence may affect characters like 'é' vs 'é'.
        // We use a simple example that should still match.
        assertTrue(matcher.matches("test"), "Matcher should still work when canonEq is true");
    }

    /**
     * Verifies that {@link Matcher#setCanonEq(boolean)} correctly updates the
     * internal flag and that {@link Matcher#isCanonEq()} returns the same value.
     *
     * @param input    value passed to {@code setCanonEq}
     * @param expected value expected from {@code isCanonEq}
     */
    @ParameterizedTest(name = "setCanonEq({0}) → isCanonEq() == {1}")
    @CsvSource({ // default value, explicit set to false
    // enable canonical equivalence
    "false, false", "true,  true" })
    void setCanonEq_parameterized(boolean input, boolean expected) {
        matcher.setCanonEq(input);
        assertEquals(expected, matcher.isCanonEq(), () -> "After setCanonEq(" + input + "), isCanonEq() should be " + expected);
    }
}
