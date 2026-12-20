package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.regex.Pattern;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ReplacingCompositeConverter_transform_Test {

    private ReplacingCompositeConverter<String> converter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
        converter = new ReplacingCompositeConverter<>();
        // Initialise the fields that the transform method depends on.
        // These fields have package‑private visibility, so they are directly accessible
        // from the test class (which resides in the same package).
        converter.pattern = Pattern.compile("foo");
        converter.replacement = "bar";
        // The 'started' flag is defined in the superclass (CompositeConverter) as
        // protected. We can set it directly because the test class is in the same
        // package and therefore has access to protected members.
        // default state; individual tests will modify as needed
        converter.started = false;
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        converter = null;
    }

    private static Stream<Arguments> provideNotStartedCases() {
        return Stream.of(Arguments.of("When the converter has not been started, the original string is returned unchanged.", "original text", "original text"));
    }

    private static Stream<Arguments> provideStartedMultipleMatchCases() {
        return Stream.of(// foo -> bar, two occurrences
        Arguments.of("Pattern `foo` replaces every occurrence with `bar` (two matches).", "foo", "bar", "foo123foo", "bar123bar"), // numeric groups replaced with '#'
        Arguments.of("Numeric pattern `\\d+` replaces each number group with `#`.", "\\d+", "#", "a1b22c", "a#b#c"), // whole string replacement
        Arguments.of("Pattern `.*` matches the whole string; replacement `X` replaces entire input.", ".*", "X", "test", "X"));
    }

    private static Stream<Arguments> provideStartedNoMatchCases() {
        return Stream.of(Arguments.of("Pattern `xyz` does not occur; input should stay unchanged.", "xyz", "ignored", "hello world", "hello world"));
    }

    private static Stream<Arguments> provideEdgeCaseCases() {
        return Stream.of(// empty input
        Arguments.of("Empty input string should remain empty.", ".*", "X", "", ""), // null input -> NPE
        Arguments.of("Null input string causes NullPointerException.", ".*", "X", null, NullPointerException.class), // empty replacement removes all 'a'
        Arguments.of("Empty replacement string removes all occurrences of `a`.", "a", "", "aaab", "b"), // lower‑case segment replacement
        Arguments.of("Pattern `[a-z]+` replaces lower‑case segment `def` with `Z`.", "[a-z]+", "Z", "ABCdefG", "ABCZG"));
    }

    private static Stream<Arguments> provideInvalidBackreferenceCases() {
        return Stream.of(Arguments.of("Replacement `$2` refers to a non‑existent group → IllegalArgumentException.", "(\\d+)", "$2", "abc123def"), Arguments.of("Replacement `$` is not a valid group reference → IllegalArgumentException.", "(\\d+)", "$", "test"));
    }

    /**
     * Configures the converter's {@code pattern}, {@code replacement} and {@code started}
     * fields according to the supplied arguments.
     */
    private void configureConverter(String patternStr, String replacement, boolean started) {
        if (patternStr != null) {
            converter.pattern = Pattern.compile(patternStr);
        } else {
            converter.pattern = null;
        }
        converter.replacement = replacement;
        converter.started = started;
    }

    /**
     * Executes {@link ReplacingCompositeConverter#transform(Object, String)} and
     * asserts either the returned value or the expected exception.
     *
     * @param description textual description for the assertion message
     * @param event       the event argument (may be {@code null})
     * @param input       the input string (may be {@code null})
     * @param expected    either the expected transformed string or an exception class
     */
//     private void invokeAndAssert(String description, Object event, String input, Object expected) {
//         if (expected instanceof Class) {
//             @SuppressWarnings("unchecked")
//             Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
//             // The lambda must conform to Executable (void return). Use a block lambda.
//             assertThrows(exClass, () -> {
//                 converter.transform(event, input);
//             }, description);
//         } else {
//             String result = converter.transform(event, input);
//             assertEquals((String) expected, result, description);
//         }
//     }

    @Test
    void transform_ShouldReturnInput_WhenConverterNotStarted() {
        // GIVEN
        String input = "foo baz foo";
        // Ensure the converter is in the "not started" state.
        converter.started = false;
        // WHEN
        String result = converter.transform("anyEvent", input);
        // THEN
        assertEquals(input, result, "When the converter is not started, transform should return the original string unchanged.");
    }

    @Test
    void transform_ShouldReplaceAllOccurrences_WhenConverterStarted() {
        // GIVEN
        String input = "foo baz foo";
        String expected = "bar baz bar";
        // Mark the converter as started so that the replacement logic is executed.
        converter.started = true;
        // WHEN
        String result = converter.transform("anyEvent", input);
        // THEN
        assertEquals(expected, result, "When the converter is started, all occurrences of the pattern should be replaced.");
    }

    @Test
    void transform_ShouldHandleEmptyInput_WhenStarted() {
        // GIVEN
        String input = "";
        String expected = "";
        converter.started = true;
        // WHEN
        String result = converter.transform("anyEvent", input);
        // THEN
        assertEquals(expected, result, "An empty input string should remain empty after transformation.");
    }

    @Test
    void transform_ShouldLeaveUnmatchedInputUnchanged_WhenStarted() {
        // GIVEN
        String input = "no match here";
        // pattern "foo" does not appear
        String expected = input;
        converter.started = true;
        // WHEN
        String result = converter.transform("anyEvent", input);
        // THEN
        assertEquals(expected, result, "If the pattern does not match, the original string should be returned unchanged.");
    }

    /**
     * Group: Converter not started (JSON group 1)
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideNotStartedCases")
    void transform_NotStarted(String description, String input, String expected) {
        // Converter must be NOT started.
        converter.started = false;
        // Pattern/replacement values are irrelevant – we keep the defaults.
        String result = converter.transform(null, input);
        assertEquals(expected, result, description);
    }

    /**
     * Group: Started – pattern matches multiple times (JSON group 2)
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideStartedMultipleMatchCases")
    void transform_Started_MultipleMatches(String description, String patternStr, String replacement, String input, Object expected) {
        // Configure the converter for this case.
        configureConverter(patternStr, replacement, true);
        invokeAndAssert(description, null, input, expected);
    }

    /**
     * Group: Started – pattern does not match (JSON group 3)
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideStartedNoMatchCases")
    void transform_Started_NoMatch(String description, String patternStr, String replacement, String input, String expected) {
        configureConverter(patternStr, replacement, true);
        invokeAndAssert(description, null, input, expected);
    }

    /**
     * Group: Edge cases (JSON group 4)
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideEdgeCaseCases")
    void transform_EdgeCases(String description, String patternStr, String replacement, String input, Object expected) {
        configureConverter(patternStr, replacement, true);
        invokeAndAssert(description, null, input, expected);
    }

    /**
     * Group: Started – replacement contains backreference (JSON group 5)
     */
    @Test
    void transform_Started_Backreference() {
        configureConverter("(\\d+)", "num$1", true);
        String input = "abc123def";
        String expected = "abcnum123def";
        invokeAndAssert("Backreference `$1` should be expanded.", null, input, expected);
    }

    /**
     * Group: Started – empty regex (matches every position) (JSON group 6)
     */
    @Test
    void transform_Started_EmptyRegex() {
        configureConverter("", "-", true);
        String input = "abc";
        String expected = "-a-b-c-";
        invokeAndAssert("Empty regex matches every position; each match replaced with '-'.", null, input, expected);
    }

    /**
     * Group: Started – replacement is null (JSON group 7)
     */
    @Test
    void transform_Started_ReplacementNull() {
        configureConverter("foo", null, true);
        String input = "foo bar";
        invokeAndAssert("Null replacement should cause NullPointerException.", null, input, NullPointerException.class);
    }

    /**
     * Group: Started – pattern is null (JSON group 8)
     */
    @Test
    void transform_Started_PatternNull() {
        // pattern field left null intentionally
        converter.pattern = null;
        converter.replacement = "any";
        converter.started = true;
        String input = "any text";
        invokeAndAssert("Null pattern should cause NullPointerException.", null, input, NullPointerException.class);
    }

    /**
     * Group: Started – zero‑width lookahead pattern (JSON group 9)
     */
    @Test
    void transform_Started_ZeroWidthLookahead() {
        configureConverter("(?=\\d)", "X", true);
        String input = "a1b2";
        String expected = "aX1bX2";
        invokeAndAssert("Zero‑width lookahead inserts `X` before each digit.", null, input, expected);
    }

    /**
     * Group: Started – Unicode character class (JSON group 10)
     */
    @Test
    void transform_Started_UnicodeClass() {
        configureConverter("\\p{L}+", "*", true);
        String input = "Привет123";
        String expected = "*123";
        invokeAndAssert("Unicode letters replaced with '*'.", null, input, expected);
    }

    /**
     * Group: Started – overlapping matches not allowed (JSON group 11)
     */
    @Test
    void transform_Started_OverlappingNotAllowed() {
        configureConverter("aba", "X", true);
        String input = "ababa";
        String expected = "Xba";
        invokeAndAssert("Only first non‑overlapping occurrence is replaced.", null, input, expected);
    }

    /**
     * Group: Started – case‑insensitive pattern (JSON group 12)
     */
    @Test
    void transform_Started_CaseInsensitive() {
        configureConverter("(?i)foo", "bar", true);
        String input = "FooFOOfoo";
        String expected = "barbarbar";
        invokeAndAssert("Case‑insensitive pattern replaces all case variants.", null, input, expected);
    }

    /**
     * Group: Started – non‑null event parameter (JSON group 13)
     */
    @Test
    void transform_Started_NonNullEvent() {
        configureConverter("t", "T", true);
        String input = "test";
        String expected = "TesT";
        // event is a non‑null string; it must not affect the result.
        invokeAndAssert("Non‑null event argument should be ignored.", "dummyEvent", input, expected);
    }

    /**
     * Group: Started – invalid replacement backreference (JSON group 14)
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideInvalidBackreferenceCases")
    void transform_Started_InvalidBackreference(String description, String patternStr, String replacement, String input) {
        configureConverter(patternStr, replacement, true);
        invokeAndAssert(description, null, input, IllegalArgumentException.class);
    }
}