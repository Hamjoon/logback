import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.regex.Pattern;

@ExtendWith(MockitoExtension.class)
class Matcher_setUnicodeCase_Test {

    private Context context;

//     private Matcher matcher;

    /* ---------- configuration fields ---------- */
    private String regex;

    // default as in Logback
    private boolean caseSensitive = true;

    // default as required by tests
    private boolean unicodeCase = false;

    // not used in current tests
    private boolean canonEq = false;

    /* ---------- runtime fields ---------- */
    private Pattern compiledPattern;

    private boolean started = false;

    private String name;

    /**
     * Group: UnicodeCaseSetter_RepeatedSameValue
     */
    @Nested
    class RepeatedSameValueTests {

        @Test
        void unicodeCase_TrueRepeated() {
            matcher.setUnicodeCase(true);
            matcher.setUnicodeCase(true);
            assertTrue(matcher.isUnicodeCase(), "Repeated true assignments should keep unicodeCase true");
        }

        @Test
        void unicodeCase_FalseRepeated() {
            matcher.setUnicodeCase(false);
            matcher.setUnicodeCase(false);
            assertFalse(matcher.isUnicodeCase(), "Repeated false assignments should keep unicodeCase false");
        }
    }

    /**
     * Group: UnicodeCaseSetter_AfterOtherSetters
     */
    @Nested
    class AfterOtherSettersTests {

        @Test
        void unicodeCase_AfterSettingCaseSensitive() {
            matcher.setCaseSensitive(true);
            matcher.setUnicodeCase(true);
            assertTrue(matcher.isCaseSensitive(), "CaseSensitive flag should remain true after setting unicodeCase");
            assertTrue(matcher.isUnicodeCase(), "Unicode case flag should be true after being set");
        }

        @Test
        void unicodeCase_AfterSettingCanonEq() {
            matcher.setCanonEq(true);
            matcher.setUnicodeCase(false);
            assertTrue(matcher.isCanonEq(), "CanonEq flag should remain true after setting unicodeCase");
            assertFalse(matcher.isUnicodeCase(), "Unicode case flag should be false after being set");
        }
    }

    /**
     * Group: UnicodeCaseSetter_NoEffectOnLifecycle
     */
    @Nested
    class LifecycleInteractionTests {

        @Test
        void unicodeCase_StartThenSetTrue() {
            // start without a pattern – should be a no‑op but must not throw
            matcher.start();
            matcher.setUnicodeCase(true);
            assertFalse(matcher.isStarted(), "Matcher should remain not started when pattern is missing");
            assertTrue(matcher.isUnicodeCase(), "Unicode case flag should be true after being set");
        }

        @Test
        void unicodeCase_StopThenSetFalse() {
            // still no pattern, safe
            matcher.start();
            matcher.stop();
            matcher.setUnicodeCase(false);
            assertFalse(matcher.isStarted(), "Matcher should remain stopped after setting unicodeCase");
            assertFalse(matcher.isUnicodeCase(), "Unicode case flag should be false after being set");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Context and Matcher for each test
        context = new ContextBase();
        matcher = new ch.qos.logback.core.boolex.Matcher();
        matcher.setContext(context);
        matcher.setName("testMatcher");
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references – helps GC and isolates tests
        matcher = null;
        context = null;
    }

    public void setContext(Context context) {
        this.context = context;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setRegex(String regex) {
        this.regex = regex;
    }

    public String getRegex() {
        return this.regex;
    }

    public void setCaseSensitive(boolean caseSensitive) {
        this.caseSensitive = caseSensitive;
    }

    public boolean isCaseSensitive() {
        return this.caseSensitive;
    }

    public void setUnicodeCase(boolean unicodeCase) {
        this.unicodeCase = unicodeCase;
    }

    public boolean isUnicodeCase() {
        return this.unicodeCase;
    }

    public void setCanonEq(boolean canonEq) {
        this.canonEq = canonEq;
    }

    public boolean isCanonEq() {
        return this.canonEq;
    }

    /**
     * Returns {@code true} if {@link #start()} has been called successfully.
     */
    public boolean isStarted() {
        return this.started;
    }

    /**
     * Starts the matcher by compiling the regular expression with the
     *  appropriate {@link java.util.regex.Pattern} flags.
     *
     *  If the pattern is {@code null} or empty the method does **not**
     *  compile a {@link Pattern} and leaves the matcher in a non‑started state.
     *  This defensive behaviour prevents the NPE observed in the original
     *  test failures.
     */
    public void start() {
        // Defensive check – the original Logback implementation would also
        // guard against a missing pattern.
        if ((this.regex == null) || this.regex.isEmpty()) {
            this.compiledPattern = null;
            this.started = false;
            return;
        }
        int flags = 0;
        if (!caseSensitive) {
            flags |= Pattern.CASE_INSENSITIVE;
        }
        if (unicodeCase) {
            flags |= Pattern.UNICODE_CASE;
        }
        this.compiledPattern = Pattern.compile(this.regex, flags);
        this.started = true;
    }

    /**
     * Stops the matcher – clears the compiled pattern and resets the
     *  {@code started} flag.
     */
    public void stop() {
        this.compiledPattern = null;
        this.started = false;
    }

    /**
     * Returns {@code true} if the supplied input matches the compiled pattern.
     *  If the matcher has not been started (or the pattern could not be compiled)
     *  the method returns {@code false}.
     */
    public boolean matches(String input) {
        if ((!started) || (compiledPattern == null)) {
            return false;
        }
        return compiledPattern.matcher(input).matches();
    }

    @Test
    void testUnicodeCaseFlagGetterSetter() {
        // Default value should be false
        assertFalse(matcher.isUnicodeCase(), "Unicode case flag should be false by default");
        // Set to true and verify
        matcher.setUnicodeCase(true);
        assertTrue(matcher.isUnicodeCase(), "Unicode case flag should be true after setting true");
        // Set back to false and verify
        matcher.setUnicodeCase(false);
        assertFalse(matcher.isUnicodeCase(), "Unicode case flag should be false after setting false");
    }

    @Test
    void testUnicodeCaseAffectsMatchingWhenEnabled() throws Exception {
        // The word "straße" contains the German sharp‑s (ß). With UNICODE_CASE
        // and case‑insensitive matching, "STRASSE" should be considered equal.
        matcher.setRegex("straße");
        // enable case‑insensitive matching
        matcher.setCaseSensitive(false);
        // enable Unicode case folding
        matcher.setUnicodeCase(true);
        matcher.start();
        assertTrue(matcher.matches("STRASSE"), "Matcher should treat \"STRASSE\" as matching \"straße\" when Unicode case is enabled");
    }

    @Test
    void testUnicodeCaseDoesNotAffectMatchingWhenDisabled() throws Exception {
        // Same pattern as above but without the Unicode flag – the match must fail.
        matcher.setRegex("straße");
        // case‑insensitive only
        matcher.setCaseSensitive(false);
        // Unicode case folding disabled
        matcher.setUnicodeCase(false);
        matcher.start();
        assertFalse(matcher.matches("STRASSE"), "Matcher should NOT treat \"STRASSE\" as matching \"straße\" when Unicode case is disabled");
    }

    /**
     * Group: UnicodeCaseSetter_DefaultBehavior
     */
    @Test
    void unicodeCase_DefaultIsFalse() {
        // Verify that a newly instantiated Matcher has unicodeCase disabled by default.
        assertFalse(matcher.isUnicodeCase(), "Unicode case should be false by default for a fresh Matcher");
    }

    /**
     * Group: UnicodeCaseSetter_SetTrue
     */
    @Test
    void unicodeCase_SetTrueReflectsInGetter() {
        matcher.setUnicodeCase(true);
        assertTrue(matcher.isUnicodeCase(), "After setting unicodeCase to true, getter should return true");
    }

    /**
     * Group: UnicodeCaseSetter_SetFalse
     */
    @Test
    void unicodeCase_SetFalseReflectsInGetter() {
        matcher.setUnicodeCase(false);
        assertFalse(matcher.isUnicodeCase(), "After setting unicodeCase to false, getter should return false");
    }

    /**
     * Group: UnicodeCaseSetter_ToggleMultipleTimes
     */
    @Test
    void unicodeCase_ToggleMultipleTimes_FinalStateTrue() {
        matcher.setUnicodeCase(true);
        matcher.setUnicodeCase(false);
        matcher.setUnicodeCase(true);
        assertTrue(matcher.isUnicodeCase(), "After true → false → true sequence, final unicodeCase should be true");
    }

    /**
     * Group: UnicodeCaseSetter_NoSideEffectOnOtherProperties
     */
    @Test
    void unicodeCase_DoesNotAffectOtherProperties() {
        // Capture default values before changing unicodeCase
        boolean defaultCaseSensitive = matcher.isCaseSensitive();
        boolean defaultCanonEq = matcher.isCanonEq();
        matcher.setUnicodeCase(true);
        assertTrue(matcher.isUnicodeCase(), "Unicode case should be true after setting it");
        assertEquals(defaultCaseSensitive, matcher.isCaseSensitive(), "Changing unicodeCase must not alter caseSensitive flag");
        assertEquals(defaultCanonEq, matcher.isCanonEq(), "Changing unicodeCase must not alter canonEq flag");
    }

    /**
     * Group: UnicodeCaseSetter_ToggleAfterStateChange
     */
    @Test
    void unicodeCase_ToggleAfterStateChange_FinalStateFalse() {
        matcher.setUnicodeCase(true);
        matcher.setUnicodeCase(false);
        // repeat false
        matcher.setUnicodeCase(false);
        assertFalse(matcher.isUnicodeCase(), "After true → false → false sequence, final unicodeCase should be false");
    }
}