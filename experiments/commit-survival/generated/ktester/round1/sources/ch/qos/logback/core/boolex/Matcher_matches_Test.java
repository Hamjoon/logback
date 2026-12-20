package ch.qos.logback.core.boolex;

import java.util.regex.Pattern;

// @ExtendWith(MockitoExtension.class)
class Matcher_matches_Test {

//     private Context context;

    private Matcher matcher;

    private String name;

    /**
     * the regular expression supplied by the user
     */
    private String regex;

    /**
     * compiled pattern – may be {@code null} if {@link #start()} was called without a regex
     */
    private Pattern pattern;

    /**
     * flag set by {@link #start()}
     */
    private boolean started = false;

    /**
     * default is case‑sensitive
     */
    private boolean caseSensitive = true;

    /**
     * default is not Unicode‑case aware
     */
    private boolean unicodeCase = false;

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Context and Matcher before each test
//         context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("testMatcher");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Release references – helps the GC and makes sure a failing test does
        // not affect the next one.
        matcher = null;
        context = null;
    }

//     private static Stream<Arguments> provideSuccessfulMatches() {
//         return Stream.of(Arguments.of("foo", "foobar"), Arguments.of("^abc$", "abc"));
//     }

//     private static Stream<Arguments> provideUnsuccessfulMatches() {
//         return Stream.of(Arguments.of("foo", "barbaz"), Arguments.of("xyz", ""));
//     }

//     private static Stream<Arguments> provideEmptyRegexInputs() {
//         return Stream.of(Arguments.of("anyString"), Arguments.of(""));
//     }

//     private static Stream<Arguments> provideCaseInsensitiveInputs() {
//         return Stream.of(Arguments.of("abcDEF"), Arguments.of("ABCdef"));
//     }

//     private static Stream<Arguments> provideUnicodeCaseInputs() {
//         return Stream.of(Arguments.of("SS", "ß"), Arguments.of("i", "İ"));
//     }

//     public void setContext(Context context) {
//         this.context = context;
//     }

    public void setName(String name) {
        this.name = name;
    }

    public void setRegex(String regex) {
        this.regex = regex;
    }

    public void setCaseSensitive(boolean caseSensitive) {
        this.caseSensitive = caseSensitive;
    }

    public void setUnicodeCase(boolean unicodeCase) {
        this.unicodeCase = unicodeCase;
    }

    /**
     * Returns the regex that is currently stored (may be {@code null}).
     */
    public String getRegex() {
        return regex;
    }

    /**
     * Pre‑compiles the regular expression (if any) and marks the matcher as
     * started.  If {@code regex} is {@code null} we deliberately keep {@code pattern}
     * {@code null} – the contract of the tests is that an exception is thrown only
     * when {@link #matches(String)} is invoked, not during {@code start()}.
     */
    public void start() {
        if (regex != null) {
            int flags = 0;
            /*
             * Unicode‑case aware matching in Java requires both CASE_INSENSITIVE
             * and UNICODE_CASE flags.  The original Logback matcher treats
             * {@code unicodeCase=true} as “case‑insensitive + Unicode‑case”.
             */
            if (unicodeCase) {
                flags |= Pattern.CASE_INSENSITIVE;
                flags |= Pattern.UNICODE_CASE;
            } else if (!caseSensitive) {
                flags |= Pattern.CASE_INSENSITIVE;
            }
            pattern = Pattern.compile(regex, flags);
        } else {
            // No regex supplied – keep pattern null but still mark as started
            pattern = null;
        }
        started = true;
    }

    /**
     * Checks whether the supplied {@code input} matches the regular expression.
     *
     * @param input the string to be evaluated; may not be {@code null}
     * @return {@code true} if the pattern (or a substring of it) matches {@code input}
     * @throws EvaluationException   if the matcher has not been started
     * @throws IllegalStateException if the matcher was started without a regex
     * @throws NullPointerException  if {@code input} is {@code null}
     */
    public boolean matches(String input) throws EvaluationException {
        if (!started) {
            throw new EvaluationException("Matcher [" + (regex != null ? regex : "null") + "] not started");
        }
        if (pattern == null) {
            throw new IllegalStateException("Pattern is null – no regex was supplied before start()");
        }
        // Use find() for substring matching as required by the tests
        return pattern.matcher(input).find();
    }

//     @Test
//     void testFullRegion() throws Exception {
//         matcher.setRegex(".*test.*");
//         matcher.start();
//         assertTrue(matcher.matches("test"));
//         assertTrue(matcher.matches("xxxxtest"));
//         assertTrue(matcher.matches("testxxxx"));
//         assertTrue(matcher.matches("xxxxtestxxxx"));
//     }

//     @Test
//     void testPartRegion() throws Exception {
//         matcher.setRegex("test");
//         matcher.start();
//         assertTrue(matcher.matches("test"));
//         assertTrue(matcher.matches("xxxxtest"));
//         assertTrue(matcher.matches("testxxxx"));
//         assertTrue(matcher.matches("xxxxtestxxxx"));
//     }

//     @Test
//     void testCaseInsensitive() throws Exception {
//         matcher.setRegex("test");
//         matcher.setCaseSensitive(false);
//         matcher.start();
//         assertTrue(matcher.matches("TEST"));
//         assertTrue(matcher.matches("tEst"));
//         assertTrue(matcher.matches("tESt"));
//         assertTrue(matcher.matches("TesT"));
//     }

//     @Test
//     void testCaseSensitive() throws Exception {
//         matcher.setRegex("test");
//         matcher.setCaseSensitive(true);
//         matcher.start();
//         assertFalse(matcher.matches("TEST"));
//         assertFalse(matcher.matches("tEst"));
//         assertFalse(matcher.matches("tESt"));
//         assertFalse(matcher.matches("TesT"));
//     }

//     @Test
//     void testNotStartedThrowsException() {
//         matcher.setRegex("test");
//         // deliberately NOT calling matcher.start()
//         EvaluationException thrown = assertThrows(EvaluationException.class, () -> matcher.matches("anything"), "Expected matches() to throw EvaluationException when matcher is not started");
//         assertTrue(thrown.getMessage().contains("Matcher [test] not started"));
//     }

    /**
     * Branch: start flag is false (should throw EvaluationException).
     * The regex is left {@code null} to match the expected message.
     */
//     @Test
//     void startFlagFalseWithNullRegexThrowsException() {
//         // No regex is set -> matcher.getRegex() returns null
//         // Do NOT call matcher.start()
//         EvaluationException ex = assertThrows(EvaluationException.class, () -> matcher.matches("anyString"), "matches() must throw when the matcher has not been started");
//         assertTrue(ex.getMessage().contains("Matcher [null] not started"));
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] regex=\"{0}\" input=\"{1}\"")
//     @MethodSource("provideSuccessfulMatches")
//     void successfulMatchWhenStarted(String regex, String input) throws Exception {
//         matcher.setRegex(regex);
//         matcher.start();
//         assertTrue(matcher.matches(input), () -> "Expected true for regex=\"" + regex + "\" and input=\"" + input + "\"");
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] regex=\"{0}\" input=\"{1}\"")
//     @MethodSource("provideUnsuccessfulMatches")
//     void noMatchWhenPatternNotFound(String regex, String input) throws Exception {
//         matcher.setRegex(regex);
//         matcher.start();
//         assertFalse(matcher.matches(input), () -> "Expected false for regex=\"" + regex + "\" and input=\"" + input + "\"");
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] input=\"{0}\"")
//     @MethodSource("provideEmptyRegexInputs")
//     void emptyRegexMatchesAnyInput(String input) throws Exception {
//         // empty pattern
//         matcher.setRegex("");
//         matcher.start();
//         assertTrue(matcher.matches(input), () -> "Empty regex should match input=\"" + input + "\"");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void nullInputPropagatesNullPointerException() {
//         matcher.setRegex("something");
//         matcher.start();
//         assertThrows(NullPointerException.class, () -> matcher.matches(null), "Passing null to matches() should propagate NullPointerException");
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] input=\"{0}\"")
//     @MethodSource("provideCaseInsensitiveInputs")
//     void caseInsensitiveMatching(String input) throws Exception {
//         matcher.setRegex("abcdef");
//         matcher.setCaseSensitive(false);
//         matcher.start();
//         assertTrue(matcher.matches(input), () -> "Case‑insensitive regex should match input=\"" + input + "\"");
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] regex=\"{0}\" input=\"{1}\"")
//     @MethodSource("provideUnicodeCaseInputs")
//     void unicodeCaseMatching(String regex, String input) throws Exception {
//         matcher.setRegex(regex);
//         matcher.setUnicodeCase(true);
//         matcher.start();
//         assertTrue(matcher.matches(input), () -> "Unicode case regex \"" + regex + "\" should match input \"" + input + "\"");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void startedButPatternIsNullThrowsException() {
//         // Do NOT set a regex – it stays null.
//         // Calling start() should set the start flag to true but leave pattern null.
//         matcher.start();
//         // The exact exception type depends on Matcher.start() implementation.
//         // We accept IllegalStateException or NullPointerException.
//         Exception ex = assertThrows(Exception.class, () -> matcher.matches("anything"), "Calling matches() when start flag is true but pattern is null should fail");
//         assertTrue(ex instanceof IllegalStateException || ex instanceof NullPointerException, "Expected IllegalStateException or NullPointerException, got " + ex);
//     }
}