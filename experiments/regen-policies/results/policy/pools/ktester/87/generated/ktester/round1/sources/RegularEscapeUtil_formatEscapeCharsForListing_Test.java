package ch.qos.logback.core.pattern.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RegularEscapeUtil_formatEscapeCharsForListing_Test {

    private RegularEscapeUtil util;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        util = new RegularEscapeUtil();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test
        util = null;
    }

    /**
     * Supplies the normal test cases (empty, single, multiple, special characters, etc.).
     */
    private static Stream<Arguments> provideEscapeCharCases() {
        return Stream.of(// Empty string – should return an empty string
        Arguments.of("", ""), // Single character
        Arguments.of("a", ", \\a"), // Multiple characters
        Arguments.of("ab", ", \\a, \\b"), // Backslash character – needs to be escaped in the result
        Arguments.of("\\", ", \\\\"), // Unicode character (snowman)
        Arguments.of("☃", ", \\☃"), // Space character among others
        Arguments.of("a b", ", \\a, \\ , \\b"));
    }

    @Test
    void formatEscapeCharsForListing_emptyString_returnsEmpty() {
        String result = util.formatEscapeCharsForListing("");
        assertEquals("", result, "Empty input should produce an empty output");
    }

    @Test
    void formatEscapeCharsForListing_singleCharacter() {
        String result = util.formatEscapeCharsForListing("a");
        // Expected: ", \a"
        assertEquals(", \\a", result);
    }

    @Test
    void formatEscapeCharsForListing_multipleCharacters() {
        String result = util.formatEscapeCharsForListing("xyz");
        // Expected: ", \x, \y, \z"
        assertEquals(", \\x, \\y, \\z", result);
    }

    @Test
    void formatEscapeCharsForListing_specialCharacters() {
        String result = util.formatEscapeCharsForListing("\t\\");
        // Expected: ", \	, \\\"  (where \t is a tab character)
        // Since the method treats each char literally, we just check the exact string
        assertEquals(", \\	, \\\\", result);
    }

    /**
     * Parameterized test that covers all normal (non‑null) inputs.
     *
     * @param input    the string passed to {@code formatEscapeCharsForListing}
     * @param expected the exact string expected to be returned
     */
    @ParameterizedTest(name = "[{index}] input=\"{0}\" ⇒ expected=\"{1}\"")
    @MethodSource("provideEscapeCharCases")
    void formatEscapeCharsForListing_variousInputs(String input, String expected) {
        String result = util.formatEscapeCharsForListing(input);
        assertEquals(expected, result, () -> "Result for input \"" + input + "\" does not match expected.");
    }

    /**
     * Verifies that a {@link NullPointerException} is thrown when {@code null}
     * is supplied. The method directly calls {@code escapeChars.length()}, so
     * a NPE is the expected behaviour.
     */
    @Test
    void formatEscapeCharsForListing_nullInput_throwsNPE() {
        assertThrows(NullPointerException.class, () -> util.formatEscapeCharsForListing(null), "Passing null should result in NullPointerException");
    }
}