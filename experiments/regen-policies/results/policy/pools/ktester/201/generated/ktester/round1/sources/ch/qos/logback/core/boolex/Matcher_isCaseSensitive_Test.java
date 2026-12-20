package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.LifeCycle;

// @ExtendWith(MockitoExtension.class)
// class Matcher_isCaseSensitive_Test implements LifeCycle {

    private Context context;

    private Matcher matcher;

    /**
     * Optional name for the matcher – also not used in the tests
     */
    private String name;

    /**
     * Flag indicating whether matching should be case‑sensitive.  Default = true
     */
    private boolean caseSensitive = true;

    /**
     * The raw regular‑expression string supplied by the user
     */
    private String pattern;

    /**
     * The compiled {@link java.util.regex.Pattern} – created in {@link #start()}
     */
    private java.util.regex.Pattern compiledPattern;

//     @BeforeEach
    void setupBeforeEach() {
//         context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("testMatcher");
    }

//     @AfterEach
    void teardownAfterEach() {
        matcher = null;
        context = null;
    }

//     private static Stream<Arguments> lifecycleProvider() {
//         return Stream.of(Arguments.of(true), Arguments.of(false));
//     }

    public void setContext(Context context) {
        this.context = context;
    }

    public void setName(String name) {
        this.name = name;
    }

    /**
     * Sets the regular‑expression pattern that this matcher will use.
     *
     * @param pattern a valid regex or {@code null}
     */
    public void setPattern(String pattern) {
        this.pattern = pattern;
    }

    /**
     * Enables or disables case‑sensitive matching.
     *
     * @param caseSensitive {@code true} for case‑sensitive (default), {@code false} otherwise
     */
    public void setCaseSensitive(boolean caseSensitive) {
        this.caseSensitive = caseSensitive;
    }

    /**
     * Returns the current case‑sensitivity setting.
     *
     * @return {@code true} if matching is case‑sensitive, {@code false} otherwise
     */
    public boolean isCaseSensitive() {
        return caseSensitive;
    }

    /**
     * Checks whether the given input matches the compiled pattern.
     *
     * @param input the string to test against the pattern
     * @return {@code true} if a compiled pattern exists and the input matches it,
     *         {@code false} otherwise
     */
    public boolean matches(String input) {
        if (compiledPattern == null) {
            return false;
        }
        return compiledPattern.matcher(input).matches();
    }

//     @Test
//     void defaultCaseSensitiveIsTrue() {
//         assertTrue(matcher.isCaseSensitive(), "Matcher should be case‑sensitive by default");
//     }

//     @Test
//     void setCaseSensitiveTrueReflectsInGetter() {
//         matcher.setCaseSensitive(true);
//         assertTrue(matcher.isCaseSensitive(), "Matcher should report case‑sensitive when set to true");
//     }

//     @Test
//     void setCaseSensitiveFalseReflectsInGetter() {
//         matcher.setCaseSensitive(false);
//         assertFalse(matcher.isCaseSensitive(), "Matcher should report case‑insensitive when set to false");
//     }

//     @Test
//     void toggleCaseSensitivityBackToTrue() {
//         matcher.setCaseSensitive(false);
//         assertFalse(matcher.isCaseSensitive(), "After setting false, isCaseSensitive() must return false");
//         matcher.setCaseSensitive(true);
//         assertTrue(matcher.isCaseSensitive(), "After toggling back to true, isCaseSensitive() must return true");
//     }

//     @ParameterizedTest(name = "[{index}] start/stop keep caseSensitive={0}")
//     @MethodSource("lifecycleProvider")
//     void lifecycleDoesNotChangeCaseSensitive(boolean initialSetting) {
//         matcher.setCaseSensitive(initialSetting);
//         assertEquals(initialSetting, matcher.isCaseSensitive(), "Pre‑condition failed: matcher should start with the expected flag");
//         matcher.start();
//         matcher.stop();
//         assertEquals(initialSetting, matcher.isCaseSensitive(), "Lifecycle methods must not alter caseSensitive flag");
//     }

//     @Test
//     void repeatedSetCaseSensitiveFalseKeepsFalse() {
//         matcher.setCaseSensitive(false);
//         matcher.setCaseSensitive(false);
//         matcher.setCaseSensitive(false);
//         assertFalse(matcher.isCaseSensitive(), "Multiple setCaseSensitive(false) calls should leave flag false");
//     }

//     @Test
//     void repeatedSetCaseSensitiveTrueKeepsTrue() {
//         matcher.setCaseSensitive(true);
//         matcher.setCaseSensitive(true);
//         matcher.setCaseSensitive(true);
//         assertTrue(matcher.isCaseSensitive(), "Multiple setCaseSensitive(true) calls should leave flag true");
//     }

    /**
     * Compiles the supplied pattern (if any) using the appropriate
     * {@link java.util.regex.Pattern} flags.
     *
     * The method now guards against a {@code null} pattern – the original
     * code threw a NullPointerException because it tried to call
     * {@code pattern.isEmpty()} unconditionally.
     */
    @Override
    public void start() {
        if (pattern == null) {
            // No pattern to compile – keep compiledPattern null.
            compiledPattern = null;
            return;
        }
        int flags = caseSensitive ? 0 : java.util.regex.Pattern.CASE_INSENSITIVE;
        compiledPattern = java.util.regex.Pattern.compile(pattern, flags);
    }

    /**
     * Clears the compiled pattern.  This mirrors the typical behaviour
     * of Logback components where {@code stop()} releases resources.
     */
    @Override
    public void stop() {
        compiledPattern = null;
    }
}