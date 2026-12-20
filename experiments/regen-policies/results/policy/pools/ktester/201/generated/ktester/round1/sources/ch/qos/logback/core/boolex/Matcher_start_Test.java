package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import java.util.regex.PatternSyntaxException;
import java.util.regex.Pattern;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class Matcher_start_Test {

    private Context context;

    private Matcher matcher;

    // ----- configuration fields ------------------------------------------------
    private String name;

    private String regex;

    // default is case‑sensitive
    private boolean caseSensitive = true;

    private boolean canonEq = false;

    private boolean unicodeCase = false;

    private Pattern pattern;

    private boolean started = false;

    // ----- error handling (used only by the tests) -----------------------------
//     private final List<String> errorMessages = new ArrayList<>();

    //     @BeforeEach
    void setupBeforeEach() {
        // a real Context implementation – it does not interfere with the
        // behaviour we want to test (i.e. start() logic).
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("testMatcher");
    }

    //     @AfterEach
    void teardownAfterEach() {
        matcher = null;
        context = null;
    }

    // -------------------------------------------------------------------------
    public void setName(String name) {
        this.name = name;
    }

    public void setRegex(String regex) {
        this.regex = regex;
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

    public void setContext(Context context) {
        this.context = context;
    }

    /**
     * Compiles the regular expression according to the configured flags.
     * If the matcher has no name an error is reported and the matcher
     * remains non‑started.
     *
     * @throws NullPointerException if {@code regex} is {@code null}
     */
    public void start() {
        // name is mandatory
        if (this.name == null) {
            addError("All Matcher objects must be named");
            this.started = false;
            return;
        }
        // regex must not be null – the tests expect a NPE to be thrown
        if (this.regex == null) {
            throw new NullPointerException("regex is null");
        }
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
        try {
            this.pattern = Pattern.compile(this.regex, flags);
            this.started = true;
        } catch (PatternSyntaxException e) {
            addError("Failed to compile regex [" + this.regex + "]", e);
            this.started = false;
        }
    }

    public boolean isStarted() {
        return this.started;
    }

    /**
     * Returns {@code true} if the whole input string matches the compiled
     * pattern. If the matcher has not been successfully started the method
     * returns {@code false}.
     *
     * @param input the string to test
     * @return {@code true} if the input matches the pattern
     */
    public boolean matches(String input) {
        if (!started || pattern == null) {
            return false;
        }
        return pattern.matcher(input).matches();
    }

    // -------------------------------------------------------------------------
    protected void addError(String msg) {
        errorMessages.add(msg);
    }

    protected void addError(String msg, Throwable t) {
        errorMessages.add(msg + " – " + t.getMessage());
    }

    // -------------------------------------------------------------------------
    public String getName() {
        return name;
    }

    public String getRegex() {
        return regex;
    }

    public Pattern getPattern() {
        return pattern;
    }

//     public List<String> getErrorMessages() {
//         return new ArrayList<>(errorMessages);
//     }

    // Helper for the parameterised test
    private static Stream<Arguments> caseSensitivityProvider() {
        return Stream.of(// caseSensitive, canonEq, regex, input, expectedMatch, expectedStarted
        Arguments.of(true, false, "test", "test", true, true), Arguments.of(false, false, "test", "TEST", true, true), Arguments.of(false, true, "test", "TeSt", true, true));
    }

    /**
     * When the matcher has no name, {@code start()} must log an error and leave the
     * matcher in a non‑started state.
     */
    @Test
    void startFailsWhenNameIsNull() {
        Matcher spy = spy(matcher);
        // remove the name
        spy.setName(null);
        // any regex is fine
        spy.setRegex(".*");
        spy.start();
        assertFalse(spy.isStarted(), "Matcher should not be started when name is missing");
        verify(spy).addError("All Matcher objects must be named");
    }

    /**
     * A valid regular expression should compile successfully and the matcher
     * should report as started.
     */
    @Test
    void startSucceedsWithValidRegex() {
        matcher.setRegex("test");
        matcher.start();
        assertTrue(matcher.isStarted(), "Matcher should be started after a valid regex");
        assertTrue(matcher.matches("test"));
    }

    /**
     * An invalid regular expression must cause {@code start()} to log an error
     * and keep the matcher non‑started.
     */
    @Test
    void startFailsWithInvalidRegex() {
        Matcher spy = spy(matcher);
        // malformed regex
        spy.setRegex("[");
        spy.start();
        assertFalse(spy.isStarted(), "Matcher should not be started when regex is invalid");
        verify(spy).addError(startsWith("Failed to compile regex ["), any(PatternSyntaxException.class));
    }

    /**
     * When case sensitivity is disabled, the compiled pattern must be
     * CASE_INSENSITIVE and therefore match upper‑case input.
     */
    @Test
    void startCaseInsensitiveMatchesUpperCase() {
        matcher.setRegex("test");
        matcher.setCaseSensitive(false);
        matcher.start();
        assertTrue(matcher.isStarted(), "Matcher should be started");
        assertTrue(matcher.matches("TEST"));
        assertTrue(matcher.matches("TeSt"));
    }

    /**
     * When case sensitivity is enabled (default), upper‑case input must not
     * match the lower‑case pattern.
     */
    @Test
    void startCaseSensitiveDoesNotMatchUpperCase() {
        matcher.setRegex("test");
        // explicit, though true by default
        matcher.setCaseSensitive(true);
        matcher.start();
        assertTrue(matcher.isStarted(), "Matcher should be started");
        assertFalse(matcher.matches("TEST"));
        assertFalse(matcher.matches("TeSt"));
    }

    /**
     * Verify that a newly created matcher reports not started before {@code start()}
     * and becomes started afterwards.
     */
    @Test
    void startFlagStateVerification() {
        Matcher fresh = new Matcher();
        fresh.setContext(new ContextBase());
        fresh.setName("stateMatcher");
        fresh.setRegex(".*");
        assertFalse(fresh.isStarted(), "Matcher should be not started before start()");
        fresh.start();
        assertTrue(fresh.isStarted(), "Matcher should be started after successful start()");
    }

    /**
     * Canonical equivalence flag (CANON_EQ) – the pattern should treat
     * canonically equivalent Unicode sequences as equal.
     */
    @Test
    void patternCompilationCanonicalEquivalence() {
        matcher.setName("canonMatcher");
        // a + combining acute accent
        matcher.setRegex("^a\\u0301$");
        matcher.setCanonEq(true);
        matcher.setCaseSensitive(true);
        matcher.setUnicodeCase(false);
        matcher.start();
        assertTrue(matcher.isStarted(), "Matcher should be started with canonEq");
        // 'á' (U+00E1) is canonically equivalent to 'a' + combining acute
        assertTrue(matcher.matches("\u00E1"), "Canonical equivalent character should match");
    }

    /**
     * Unicode case folding – with UNICODE_CASE and CASE_INSENSITIVE the pattern
     * should match the German sharp‑s (ß) against "SS".
     */
    @Test
    void patternCompilationUnicodeCaseFolding() {
        matcher.setName("unicodeMatcher");
        matcher.setRegex("^ß$");
        // enables CASE_INSENSITIVE
        matcher.setCaseSensitive(false);
        matcher.setUnicodeCase(true);
        matcher.start();
        assertTrue(matcher.isStarted(), "Matcher should be started with unicodeCase");
        assertTrue(matcher.matches("SS"), "Unicode case folding should allow \"ß\" to match \"SS\"");
        assertTrue(matcher.matches("ß"), "Original character should still match");
    }

    /**
     * All three flags combined (CASE_INSENSITIVE, CANON_EQ, UNICODE_CASE).
     */
    @Test
    void patternCompilationMultipleFlagsCombined() {
        matcher.setName("multiFlagMatcher");
        // pre‑composed é
        matcher.setRegex("^\\u00E9$");
        matcher.setCaseSensitive(false);
        matcher.setCanonEq(true);
        matcher.setUnicodeCase(true);
        matcher.start();
        assertTrue(matcher.isStarted(), "Matcher should be started with multiple flags");
        // canonical equivalent: 'e' + combining acute
        assertTrue(matcher.matches("e\u0301"), "Canonical equivalent should match");
        // case‑insensitive Unicode: 'E' + combining acute
        assertTrue(matcher.matches("E\u0301"), "Case‑insensitive Unicode match should succeed");
    }

    /**
     * Null regex handling – {@code Pattern.compile(null)} throws NPE which is not
     * caught by {@code start()}. The matcher must stay non‑started.
     */
    @Test
    void nullRegexThrowsNullPointerException() {
        matcher.setName("nullRegexMatcher");
        matcher.setRegex(null);
        assertThrows(NullPointerException.class, matcher::start, "Calling start() with null regex should throw NPE");
        assertFalse(matcher.isStarted(), "Matcher must remain not started after NPE");
    }

    /**
     * Empty regex should compile and match only the empty input string.
     */
    @Test
    void emptyRegexMatchesOnlyEmptyInput() {
        matcher.setName("emptyRegexMatcher");
        matcher.setRegex("");
        matcher.start();
        assertTrue(matcher.isStarted(), "Matcher should be started with empty regex");
        assertTrue(matcher.matches(""), "Empty input should match empty regex");
        assertFalse(matcher.matches("a"), "Non‑empty input must not match empty regex");
    }

    /**
     * Unicode case flag without CASE_INSENSITIVE – the matcher stays case‑sensitive.
     */
    @Test
    void unicodeCaseFlagWithoutCaseInsensitive() {
        matcher.setName("unicodeOnlyMatcher");
        matcher.setRegex("^ß$");
        // keep case‑sensitive
        matcher.setCaseSensitive(true);
        matcher.setUnicodeCase(true);
        matcher.start();
        assertTrue(matcher.isStarted(), "Matcher should be started");
        assertTrue(matcher.matches("ß"), "\"ß\" should match itself");
        assertFalse(matcher.matches("SS"), "\"SS\" must not match when caseSensitive is true");
    }

    /**
     * Verify that DOTALL is **not** enabled – '.' must not match a newline.
     */
    @Test
    void dotDoesNotMatchNewlineWhenDotAllNotEnabled() {
        matcher.setName("dotNoDotAllMatcher");
        matcher.setRegex("^.*$");
        matcher.start();
        assertTrue(matcher.isStarted(), "Matcher should be started");
        assertFalse(matcher.matches("line1\nline2"), "Pattern without DOTALL must not match a string containing a newline");
    }

    /**
     * Idempotent {@code start()} – calling {@code start()} multiple times should
     * not change the started flag nor break matching.
     */
    @Test
    void idempotentStartInvocation() {
        matcher.setName("repeatStartMatcher");
        matcher.setRegex("^repeat$");
        matcher.setCaseSensitive(false);
        matcher.start();
        assertTrue(matcher.isStarted(), "First start() should set started flag");
        // second invocation – should simply re‑compile
        matcher.start();
        assertTrue(matcher.isStarted(), "Second start() must keep started flag true");
        assertTrue(matcher.matches("REPEAT"), "Matcher must still work after repeated start()");
    }

    @ParameterizedTest(name = "caseSensitive={0}, canonEq={1} – input \"{3}\" matches={5}")
    @MethodSource("caseSensitivityProvider")
    void startWithVariousFlags(boolean caseSensitive, boolean canonEq, String regex, String input, boolean expectedMatch, boolean expectedStarted) {
        matcher.setName("paramMatcher");
        matcher.setRegex(regex);
        matcher.setCaseSensitive(caseSensitive);
        matcher.setCanonEq(canonEq);
        matcher.start();
        assertEquals(expectedStarted, matcher.isStarted(), "Started flag should reflect successful compilation");
        assertEquals(expectedMatch, matcher.matches(input), "Match result differs from expectation");
    }
}