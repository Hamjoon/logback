package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.regex.Pattern;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReplacingCompositeConverter_transform_Test {

    private ReplacingCompositeConverter<String> converter;

    private static final String EVENT = "dummy-event";

    /**
     * Creates a fresh converter instance before each test.
     */
    @BeforeEach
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
    @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

    /**
     * Helper that forces the protected {@code started} flag to {@code true} using reflection.
     */
    private void markAsStarted() throws Exception {
        Class<?> clazz = converter.getClass();
        while (clazz != null) {
            try {
                Field startedField = clazz.getDeclaredField("started");
                startedField.setAccessible(true);
                startedField.set(converter, true);
                return;
            } catch (NoSuchFieldException ignored) {
                // try the superclass
                clazz = clazz.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field 'started' not found in class hierarchy of " + converter.getClass());
    }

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

    private static Stream<Arguments> startedFlagHandlingProvider() {
        return Stream.of(// not started – input unchanged
        Arguments.of("Not started → return original string", null, null, "original message", "original message", false, null), // started – simple replacement
        Arguments.of("Started → simple replacement", "a(b)c", "xyz", "abc123", "xyz123", true, null), // started – pattern does not match
        Arguments.of("Started → pattern not present", "zzz", "yyy", "no match here", "no match here", true, null), // started – back‑reference replacement
        Arguments.of("Started → back‑reference $1X", "a(b+)", "$1X", "abbb", "bbbX", true, null), // started – empty input string
        Arguments.of("Started → empty input returns empty", ".*", "anything", "", "", true, null));
    }

    private static Stream<Arguments> nullInputHandlingProvider() {
        return Stream.of(// not started, null input → null returned
        Arguments.of("Not started & null input → null", false, null, null, null), // started, null input → NPE from Matcher
        Arguments.of("Started & null input → NPE", true, null, null, NullPointerException.class));
    }

    /**
     * When the converter is not started, {@code transform} must return the original string.
     */
    @Test
    void transform_returnsInputWhenNotStarted() {
        // GIVEN – a non‑started converter (default state)
        String input = "the quick brown fox";
        // WHEN
        String result = converter.transform(EVENT, input);
        // THEN
        assertEquals(input, result, "When not started, transform should return the original input");
    }

    /**
     * When the converter is started, the configured pattern must replace matching substrings.
     */
    @Test
    void transform_appliesPatternWhenStarted() throws Exception {
        // GIVEN
        converter.regex = "foo";
        converter.replacement = "bar";
        converter.pattern = Pattern.compile(converter.regex);
        // simulate a successful start()
        markAsStarted();
        String input = "foo baz foo qux";
        // WHEN
        String result = converter.transform(EVENT, input);
        // THEN
        assertEquals("bar baz bar qux", result, "When started, transform should replace all occurrences of the regex with the replacement");
    }

    /**
     * Verify that an empty replacement works as expected (i.e., removal of matches).
     */
    @Test
    void transform_withEmptyReplacementRemovesMatches() throws Exception {
        // GIVEN
        converter.regex = "a+";
        converter.replacement = "";
        converter.pattern = Pattern.compile(converter.regex);
        markAsStarted();
        String input = "baaaad aaa";
        // WHEN
        String result = converter.transform(EVENT, input);
        // THEN
        assertEquals("bd ", result, "Empty replacement should delete all substrings matching the pattern");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("startedFlagHandlingProvider")
    void startedFlagHandling(String description, String regex, String replacement, String input, String expected, boolean shouldStart, Class<? extends Throwable> expectedException) throws Exception {
        // Configure converter according to the parameters
        configure(regex, replacement);
        if (shouldStart) {
            markAsStarted();
        }
        // Act & Assert
        if (expectedException != null) {
            assertThrows(expectedException, () -> converter.transform(null, input), description);
        } else {
            String result = converter.transform(null, input);
            assertEquals(expected, result, description);
        }
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullInputHandlingProvider")
    void nullInputHandling(String description, boolean shouldStart, String input, Object expectedResult, Class<? extends Throwable> expectedException) throws Exception {
        // No regex/replacement needed for these cases
        configure(null, null);
        if (shouldStart) {
            markAsStarted();
        }
        if (expectedException != null) {
            assertThrows(expectedException, () -> converter.transform(null, input), description);
        } else {
            String result = converter.transform(null, input);
            assertNull(result, description);
        }
    }

    @Test
    void multipleOccurrencesReplacement() throws Exception {
        // GIVEN
        configure("cat", "dog");
        markAsStarted();
        String input = "catapult cat cat";
        // WHEN
        String result = converter.transform(EVENT, input);
        // THEN
        assertEquals("dogapult dog dog", result, "All occurrences, including those inside larger words, must be replaced");
    }

    @Test
    void emptyReplacementDeletion() throws Exception {
        // GIVEN
        configure("a+", "");
        markAsStarted();
        String input = "aaabbaa";
        // WHEN
        String result = converter.transform(EVENT, input);
        // THEN
        assertEquals("bb", result, "All runs of 'a' must be removed, leaving only 'bb'");
    }

    @Test
    void literalDollarSignReplacement() throws Exception {
        // GIVEN
        // $$ → literal $
        configure("a", "$$");
        markAsStarted();
        String input = "a";
        // WHEN
        String result = converter.transform(EVENT, input);
        // THEN
        assertEquals("$", result, "Replacement $$ should produce a single literal $");
    }

    @Test
    void emptyPatternMatchesEveryPosition() throws Exception {
        // GIVEN
        // empty regex
        configure("", "X");
        markAsStarted();
        String input = "abc";
        // WHEN
        String result = converter.transform(EVENT, input);
        // THEN
        assertEquals("XaXbXcX", result, "Empty regex should insert replacement at start, between chars, and at end");
    }

    @Test
    void nonExistentBackreferenceThrows() throws Exception {
        // GIVEN
        // $2 refers to a non‑existent group
        configure("(a)", "$2");
        markAsStarted();
        String input = "a";
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> converter.transform(EVENT, input), "Using a backreference to a non‑existent group must throw IllegalArgumentException");
    }

    @Test
    void eventParameterIsIgnored() throws Exception {
        // GIVEN
        configure("test", "ok");
        markAsStarted();
        String input = "test";
        // WHEN
        // non‑null event (must be a String because the converter is typed with <String>)
        String result = converter.transform("any-event", input);
        // THEN
        assertEquals("ok", result, "The event argument should have no influence on the transformation");
    }

    @Test
    void nullPatternThrowsWhenStarted() throws Exception {
        // GIVEN – started but pattern left null
        configure(null, "any");
        markAsStarted();
        String input = "sample";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> converter.transform(EVENT, input), "Null pattern should cause NPE when transform is invoked");
    }

    @Test
    void nullPatternAndReplacementThrowsWhenStarted() throws Exception {
        // GIVEN – both pattern and replacement are null
        configure(null, null);
        markAsStarted();
        String input = "another";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> converter.transform(EVENT, input), "Null pattern (and replacement) must cause NPE");
    }

    @Test
    void nullReplacementThrowsWhenStarted() throws Exception {
        // GIVEN – valid pattern but null replacement
        configure("text", null);
        markAsStarted();
        String input = "text";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> converter.transform(EVENT, input), "Null replacement should cause NPE from Matcher.replaceAll(null)");
    }
}
