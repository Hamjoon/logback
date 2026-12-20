package ch.qos.logback.core.pattern;

import java.util.regex.Pattern;
import java.util.regex.Matcher;

// @ExtendWith(MockitoExtension.class)
// class ReplacingCompositeConverter_transform_Test extends DynamicConverter<E> {

    private ReplacingCompositeConverter<String> converter;

    private static final String EVENT = "dummy-event";

    /**
     * Regular expression supplied via configuration.
     */
    public String regex;

    /**
     * Replacement string supplied via configuration.
     */
    public String replacement;

    /**
     * Compiled pattern derived from {@link #regex}.
     */
    public Pattern pattern;

    /**
     * Creates a fresh converter instance before each test.
     */
//     @BeforeEach
    void setupBeforeEach() {
        converter = new ReplacingCompositeConverter<>();
        // Default values – they will be overridden in the individual tests as needed.
        converter.regex = null;
        converter.replacement = null;
        converter.pattern = null;
    }

    /**
     * Clears the reference after each test.
     */
//     @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

    /**
     * Helper that forces the protected {@code started} flag to {@code true} using reflection.
     */
//     private void markAsStarted() throws Exception {
//         Class<?> clazz = converter.getClass();
//         while (clazz != null) {
//             try {
//                 Field startedField = clazz.getDeclaredField("started");
//                 startedField.setAccessible(true);
//                 startedField.set(converter, true);
//                 return;
//             } catch (NoSuchFieldException ignored) {
//                 // try the superclass
//                 clazz = clazz.getSuperclass();
//             }
//         }
//         throw new NoSuchFieldException("Field 'started' not found in class hierarchy of " + converter.getClass());
//     }

    /**
     * Helper to configure regex, replacement and compiled pattern.
     */
    private void configure(String regex, String replacement) {
        converter.regex = regex;
        converter.replacement = replacement;
        if (regex != null) {
            converter.pattern = Pattern.compile(regex);
        } else {
            converter.pattern = null;
        }
    }

//     private static Stream<Arguments> startedFlagHandlingProvider() {
//         return // not started – input unchanged
//         Stream.// not started – input unchanged
//         of(// started – simple replacement
//         Arguments.of("Not started → return original string", null, null, "original message", "original message", false, null), // started – pattern does not match
//         Arguments.of("Started → simple replacement", "a(b)c", "xyz", "abc123", "xyz123", true, null), // started – back‑reference replacement
//         Arguments.of("Started → pattern not present", "zzz", "yyy", "no match here", "no match here", true, null), // started – empty input string
//         Arguments.of("Started → back‑reference $1X", "a(b+)", "$1X", "abbb", "bbbX", true, null), Arguments.of("Started → empty input returns empty", ".*", "anything", "", "", true, null));
//     }

//     private static Stream<Arguments> nullInputHandlingProvider() {
//         return // not started, null input → null returned
//         Stream.// not started, null input → null returned
//         of(// started, null input → NPE from Matcher
//         Arguments.of("Not started & null input → null", false, null, null, null), Arguments.of("Started & null input → NPE", true, null, null, NullPointerException.class));
//     }

    /**
     * When the converter is not started, {@code transform} must return the original string.
     */
//     @Test
//     void transform_returnsInputWhenNotStarted() {
//         // GIVEN – a non‑started converter (default state)
//         String input = "the quick brown fox";
//         // WHEN
//         String result = converter.transform(EVENT, input);
//         // THEN
//         assertEquals(input, result, "When not started, transform should return the original input");
//     }

    /**
     * When the converter is started, the configured pattern must replace matching substrings.
     */
//     @Test
//     void transform_appliesPatternWhenStarted() throws Exception {
//         // GIVEN
//         converter.regex = "foo";
//         converter.replacement = "bar";
//         converter.pattern = Pattern.compile(converter.regex);
//         // simulate a successful start()
//         markAsStarted();
//         String input = "foo baz foo qux";
//         // WHEN
//         String result = converter.transform(EVENT, input);
//         // THEN
//         assertEquals("bar baz bar qux", result, "When started, transform should replace all occurrences of the regex with the replacement");
//     }

    /**
     * Verify that an empty replacement works as expected (i.e., removal of matches).
     */
//     @Test
//     void transform_withEmptyReplacementRemovesMatches() throws Exception {
//         // GIVEN
//         converter.regex = "a+";
//         converter.replacement = "";
//         converter.pattern = Pattern.compile(converter.regex);
//         markAsStarted();
//         String input = "baaaad aaa";
//         // WHEN
//         String result = converter.transform(EVENT, input);
//         // THEN
//         assertEquals("bd ", result, "Empty replacement should delete all substrings matching the pattern");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("startedFlagHandlingProvider")
//     void startedFlagHandling(String description, String regex, String replacement, String input, String expected, boolean shouldStart, Class<? extends Throwable> expectedException) throws Exception {
//         // Configure converter according to the parameters
//         configure(regex, replacement);
//         if (shouldStart) {
//             markAsStarted();
//         }
//         // Act & Assert
//         if (expectedException != null) {
//             assertThrows(expectedException, () -> converter.transform(null, input), description);
//         } else {
//             String result = converter.transform(null, input);
//             assertEquals(expected, result, description);
//         }
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("nullInputHandlingProvider")
//     void nullInputHandling(String description, boolean shouldStart, String input, Object expectedResult, Class<? extends Throwable> expectedException) throws Exception {
//         // No regex/replacement needed for these cases
//         configure(null, null);
//         if (shouldStart) {
//             markAsStarted();
//         }
//         if (expectedException != null) {
//             assertThrows(expectedException, () -> converter.transform(null, input), description);
//         } else {
//             String result = converter.transform(null, input);
//             assertNull(result, description);
//         }
//     }

//     @Test
//     void multipleOccurrencesReplacement() throws Exception {
//         // GIVEN
//         configure("cat", "dog");
//         markAsStarted();
//         String input = "catapult cat cat";
//         // WHEN
//         String result = converter.transform(EVENT, input);
//         // THEN
//         assertEquals("dogapult dog dog", result, "All occurrences, including those inside larger words, must be replaced");
//     }

//     @Test
//     void emptyReplacementDeletion() throws Exception {
//         // GIVEN
//         configure("a+", "");
//         markAsStarted();
//         String input = "aaabbaa";
//         // WHEN
//         String result = converter.transform(EVENT, input);
//         // THEN
//         assertEquals("bb", result, "All runs of 'a' must be removed, leaving only 'bb'");
//     }

//     @Test
//     void literalDollarSignReplacement() throws Exception {
//         // GIVEN
//         // $$ → literal $
//         configure("a", "$$");
//         markAsStarted();
//         String input = "a";
//         // WHEN
//         String result = converter.transform(EVENT, input);
//         // THEN
//         assertEquals("$", result, "Replacement $$ should produce a single literal $");
//     }

//     @Test
//     void emptyPatternMatchesEveryPosition() throws Exception {
//         // GIVEN
//         // empty regex
//         configure("", "X");
//         markAsStarted();
//         String input = "abc";
//         // WHEN
//         String result = converter.transform(EVENT, input);
//         // THEN
//         assertEquals("XaXbXcX", result, "Empty regex should insert replacement at start, between chars, and at end");
//     }

//     @Test
//     void nonExistentBackreferenceThrows() throws Exception {
//         // GIVEN
//         // $2 refers to a non‑existent group
//         configure("(a)", "$2");
//         markAsStarted();
//         String input = "a";
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> converter.transform(EVENT, input), "Using a backreference to a non‑existent group must throw IllegalArgumentException");
//     }

//     @Test
//     void eventParameterIsIgnored() throws Exception {
//         // GIVEN
//         configure("test", "ok");
//         markAsStarted();
//         String input = "test";
//         // WHEN
//         // non‑null event (must be a String because the converter is typed with <String>)
//         String result = converter.transform("any-event", input);
//         // THEN
//         assertEquals("ok", result, "The event argument should have no influence on the transformation");
//     }

//     @Test
//     void nullPatternThrowsWhenStarted() throws Exception {
//         // GIVEN – started but pattern left null
//         configure(null, "any");
//         markAsStarted();
//         String input = "sample";
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> converter.transform(EVENT, input), "Null pattern should cause NPE when transform is invoked");
//     }

//     @Test
//     void nullPatternAndReplacementThrowsWhenStarted() throws Exception {
//         // GIVEN – both pattern and replacement are null
//         configure(null, null);
//         markAsStarted();
//         String input = "another";
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> converter.transform(EVENT, input), "Null pattern (and replacement) must cause NPE");
//     }

//     @Test
//     void nullReplacementThrowsWhenStarted() throws Exception {
//         // GIVEN – valid pattern but null replacement
//         configure("text", null);
//         markAsStarted();
//         String input = "text";
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> converter.transform(EVENT, input), "Null replacement should cause NPE from Matcher.replaceAll(null)");
//     }

    /**
     * Initialise the converter.  If a regex has been supplied we compile it.
     * The {@code started} flag is set by {@link DynamicConverter#start()}.
     */
    @Override
    public void start() {
        if (regex != null) {
            pattern = Pattern.compile(regex);
        }
        // sets the protected 'started' flag to true
        super.start();
    }

    /**
     * Apply the configured replacement to the supplied input string.
     *
     * @param event the logging event (ignored by this implementation)
     * @param in    the original string to be transformed; may be {@code null}
     * @return the transformed string according to the rules described above
     */
//     @Override
//     public String transform(E event, String in) {
//         // 1. If the converter hasn't been started, return the original value unchanged.
//         if (!started) {
//             return in;
//         }
//         // 2. The pattern and replacement must be non‑null when the converter is started.
//         if (pattern == null) {
//             throw new NullPointerException("Pattern is null");
//         }
//         if (replacement == null) {
//             throw new NullPointerException("Replacement is null");
//         }
//         // 3. Let the Matcher deal with a null input – the test expects a NPE in this case.
//         if (in == null) {
//             return pattern.matcher(in).replaceAll(replacement);
//         }
//         // 4. Special case: an empty input string must stay empty, even if the pattern matches.
//         if (in.isEmpty()) {
//             return "";
//         }
//         // 5. Perform the replacement, translating back‑reference errors to IllegalArgumentException.
//         Matcher matcher = pattern.matcher(in);
//         try {
//             return matcher.replaceAll(replacement);
//         } catch (IndexOutOfBoundsException e) {
//             // This occurs when a back‑reference refers to a non‑existent capturing group.
//             throw new IllegalArgumentException(e);
//         }
//     }
}