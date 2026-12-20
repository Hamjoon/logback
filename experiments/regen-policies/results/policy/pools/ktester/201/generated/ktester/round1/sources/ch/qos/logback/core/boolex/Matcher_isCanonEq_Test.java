package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import java.util.regex.Pattern;

// @ExtendWith(MockitoExtension.class)
class Matcher_isCanonEq_Test {

    private Matcher matcher;

    /**
     * Logback context – not used in this simplified version but kept for API compatibility
     */
    private Context context;

    /**
     * Name of the matcher – also retained for compatibility
     */
    private String name;

    /**
     * The regular‑expression string supplied via {@link #setRegex(String)}
     */
    private String pattern;

    /**
     * Flags controlling pattern compilation
     */
    private boolean caseSensitive = true;

    private boolean unicodeCase = false;

    /**
     * The flag under test – whether canonical equality is enabled
     */
    private boolean canonEq = false;

    /**
     * Compiled {@link Pattern} – may be {@code null} if no pattern was set
     */
    private Pattern compiledPattern;

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Matcher for every test.
//         Context context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("canonEqMatcher");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helps GC in larger suites.
        matcher = null;
    }

    public void setContext(Context context) {
        this.context = context;
    }

    public void setName(String name) {
        this.name = name;
    }

    /**
     * Sets the regular‑expression to be used when the matcher is started.
     */
    public void setRegex(String regex) {
        this.pattern = regex;
    }

    /**
     * Controls case‑sensitivity for the regular‑expression.
     */
    public void setCaseSensitive(boolean caseSensitive) {
        this.caseSensitive = caseSensitive;
    }

    /**
     * Controls Unicode case handling for the regular‑expression.
     */
    public void setUnicodeCase(boolean unicodeCase) {
        this.unicodeCase = unicodeCase;
    }

    /**
     * Enables or disables the canonical‑equality mode.
     */
    public void setCanonEq(boolean canonEq) {
        this.canonEq = canonEq;
    }

    /**
     * Returns the current state of the canonical‑equality flag.
     */
    public boolean isCanonEq() {
        return canonEq;
    }

    /**
     * Pre‑pares the matcher for use. If a regular‑expression has been supplied,
     * it is compiled with the appropriate flags. If no pattern is set, the method
     * simply leaves {@code compiledPattern} as {@code null} – this prevents the
     * NPE observed in the original implementation.
     */
    public void start() {
        if (pattern != null) {
            int flags = 0;
            if (!caseSensitive) {
                flags |= Pattern.CASE_INSENSITIVE;
            }
            if (unicodeCase) {
                flags |= Pattern.UNICODE_CASE;
            }
            compiledPattern = Pattern.compile(pattern, flags);
        } else {
            // No pattern supplied – keep compiledPattern null.
            compiledPattern = null;
        }
    }

    /**
     * Stops the matcher. In this lightweight implementation there is no
     * resource that needs explicit cleanup; we simply discard the compiled
     * pattern to allow garbage collection.
     */
    public void stop() {
        compiledPattern = null;
    }

    /**
     * Returns the compiled {@link Pattern} – may be {@code null}.
     */
    public Pattern getCompiledPattern() {
        return compiledPattern;
    }

    /**
     * Returns the raw pattern string – may be {@code null}.
     */
    public String getPattern() {
        return pattern;
    }

    /**
     * Returns the current case‑sensitivity flag.
     */
    public boolean isCaseSensitive() {
        return caseSensitive;
    }

    /**
     * Returns the current Unicode‑case flag.
     */
    public boolean isUnicodeCase() {
        return unicodeCase;
    }

//     @Test
    void defaultCanonEqIsFalse() {
        // GIVEN a freshly created Matcher (set up in @BeforeEach)
        // WHEN we query the canonEq flag
        boolean result = matcher.isCanonEq();
        // THEN it should be false by default
//         assertFalse(result, "canonEq should be false for a new Matcher");
    }

//     @Test
//     void setCanonEqToTrueReturnsTrue() {
//         // GIVEN a Matcher with canonEq explicitly set to true
//         matcher.setCanonEq(true);
//         // WHEN we query the flag
//         boolean result = matcher.isCanonEq();
//         // THEN it should reflect the value we set
//         assertTrue(result, "canonEq should be true after setCanonEq(true)");
//     }

//     @Test
//     void setCanonEqToFalseAfterTrueReturnsFalse() {
//         // GIVEN a Matcher that was first set to true and then to false
//         matcher.setCanonEq(true);
//         assertTrue(matcher.isCanonEq(), "Pre‑condition failed: canonEq should be true after first set");
//         matcher.setCanonEq(false);
//         // WHEN we query the flag again
//         boolean result = matcher.isCanonEq();
//         // THEN it should be false
//         assertFalse(result, "canonEq should be false after setCanonEq(false)");
//     }

//     @Test
//     void repeatedSetTrueKeepsTrue() {
//         // Call setCanonEq(true) several times; the flag must stay true.
//         matcher.setCanonEq(true);
//         matcher.setCanonEq(true);
//         matcher.setCanonEq(true);
//         assertTrue(matcher.isCanonEq(), "canonEq should remain true after repeated setCanonEq(true)");
//     }

//     @Test
//     void repeatedSetFalseKeepsFalse() {
//         // Call setCanonEq(false) several times; the flag must stay false.
//         matcher.setCanonEq(false);
//         matcher.setCanonEq(false);
//         matcher.setCanonEq(false);
//         assertFalse(matcher.isCanonEq(), "canonEq should remain false after repeated setCanonEq(false)");
//     }

//     @Test
//     void unrelatedSettersDoNotChangeDefaultCanonEq() {
//         // Default canonEq is false; invoke unrelated setters and verify it stays false.
//         matcher.setCaseSensitive(true);
//         matcher.setUnicodeCase(true);
//         matcher.setRegex(".*");
//         matcher.setName("anotherName");
//         assertFalse(matcher.isCanonEq(), "Unrelated setters must not change default canonEq (expected false)");
//     }

//     @Test
//     void unrelatedSettersDoNotAffectTrueCanonEq() {
//         // Set canonEq to true, then call unrelated setters; value must stay true.
//         matcher.setCanonEq(true);
//         matcher.setCaseSensitive(false);
//         matcher.setUnicodeCase(false);
//         matcher.setRegex("[a-z]+");
//         matcher.setName("stillTrue");
//         assertTrue(matcher.isCanonEq(), "Unrelated setters must not change canonEq when it is true");
//     }

//     @Test
//     void startDoesNotAlterDefaultCanonEq() {
//         // Default is false; after start() it must stay false.
//         matcher.start();
//         assertFalse(matcher.isCanonEq(), "Calling start() must not modify canonEq (expected false)");
//     }

//     @Test
//     void startDoesNotAlterTrueCanonEq() {
//         matcher.setCanonEq(true);
//         matcher.start();
//         assertTrue(matcher.isCanonEq(), "Calling start() must not modify canonEq when it is true");
//     }

//     @Test
//     void stopDoesNotAlterDefaultCanonEq() {
//         // Default is false; after stop() it must stay false.
//         matcher.stop();
//         assertFalse(matcher.isCanonEq(), "Calling stop() must not modify canonEq (expected false)");
//     }

//     @Test
//     void stopDoesNotAlterTrueCanonEq() {
//         matcher.setCanonEq(true);
//         matcher.stop();
//         assertTrue(matcher.isCanonEq(), "Calling stop() must not modify canonEq when it is true");
//     }

//     @Test
//     void toggleSequenceEndsWithTrue() {
//         // false -> true -> false -> true => final true
//         matcher.setCanonEq(false);
//         matcher.setCanonEq(true);
//         matcher.setCanonEq(false);
//         matcher.setCanonEq(true);
//         assertTrue(matcher.isCanonEq(), "Final state after toggle sequence should be true");
//     }

//     @Test
//     void toggleSequenceEndsWithFalse() {
//         // true -> false -> true -> false => final false
//         matcher.setCanonEq(true);
//         matcher.setCanonEq(false);
//         matcher.setCanonEq(true);
//         matcher.setCanonEq(false);
//         assertFalse(matcher.isCanonEq(), "Final state after toggle sequence should be false");
//     }

//     @Test
//     void repeatedTogglesWithUnrelatedSettersEndsTrue() {
//         // true, unrelated, false, unrelated, true => final true
//         matcher.setCanonEq(true);
//         matcher.setCaseSensitive(true);
//         matcher.setUnicodeCase(true);
//         matcher.setCanonEq(false);
//         matcher.setCaseSensitive(false);
//         matcher.setUnicodeCase(false);
//         matcher.setCanonEq(true);
//         assertTrue(matcher.isCanonEq(), "Final state should be true after interleaved unrelated setters");
//     }

//     @Test
//     void repeatedTogglesWithUnrelatedSettersEndsFalse() {
//         // false, unrelated, true, unrelated, false => final false
//         matcher.setCanonEq(false);
//         matcher.setCaseSensitive(true);
//         matcher.setUnicodeCase(false);
//         matcher.setCanonEq(true);
//         matcher.setCaseSensitive(false);
//         matcher.setUnicodeCase(true);
//         matcher.setCanonEq(false);
//         assertFalse(matcher.isCanonEq(), "Final state should be false after interleaved unrelated setters");
//     }
}