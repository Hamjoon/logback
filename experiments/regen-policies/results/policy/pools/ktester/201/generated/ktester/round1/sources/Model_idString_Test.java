package ch.qos.logback.core.model;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit tests for {@link Model#idString()}.
 */
@ExtendWith(MockitoExtension.class)
class Model_idString_Test {

    private Model model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Model instance before each test
        model = new Model();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release reference – not strictly required but keeps the pattern clear
        model = null;
    }

    /**
     * Supplies the test data for {@link #idString_variousScenarios(String, int, String, String)}.
     */
    private static Stream<Arguments> idStringProvider() {
        return Stream.of(
                Arguments.of("INFO", 10, "<INFO> at line 10",
                        "Standard case with a typical tag and a positive line number."),
                Arguments.of("", 0, "<> at line 0",
                        "Tag is an empty string and line number is zero (default value)."),
                Arguments.of(null, 5, "<null> at line 5",
                        "Tag is explicitly set to null; Java string concatenation yields the literal \"null\"."),
                Arguments.of("  WARN  ", 123, "<  WARN  > at line 123",
                        "Tag contains leading and trailing whitespace; whitespace should be preserved in the output."),
                Arguments.of("ERROR", -1, "<ERROR> at line -1",
                        "Negative line number to verify that the method does not enforce positivity."),
                Arguments.of("MAX", Integer.MAX_VALUE, "<MAX> at line " + Integer.MAX_VALUE,
                        "Maximum int value for line number to test handling of large numbers."),
                Arguments.of("<<tag>>", 42, "<<tag>> at line 42",
                        "Tag includes characters that could be confused with the surrounding delimiters; they should be treated as ordinary characters.")
        );
    }

    @Test
    void idString_returnsFormattedStringWithTagAndLineNumber() {
        // given
        String expectedTag = "configuration";
        int expectedLine = 42;
        model.setTag(expectedTag);
        model.setLineNumber(expectedLine);
        // when
        String result = model.idString();
        // then
        String expected = "<" + expectedTag + "> at line " + expectedLine;
        assertEquals(expected, result,
                "idString() should format tag and line number as \"<tag> at line lineNumber\"");
    }

    @Test
    void idString_handlesDefaultValues() {
        // given: a freshly constructed Model has default values (tag == null, lineNumber == 0)
        // when
        String result = model.idString();
        // then
        String expected = "<null> at line 0";
        assertEquals(expected, result,
                "idString() should correctly handle default (null) tag and line number 0");
    }

    /**
     * Parameterised test that validates {@link Model#idString()} against a variety of scenarios.
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("idStringProvider")
    void idString_variousScenarios(String tag, int lineNumber, String expected, String description) {
        // given
        model.setTag(tag);
        model.setLineNumber(lineNumber);
        // when
        String actual = model.idString();
        // then
        assertEquals(expected, actual, () -> "Failed scenario: " + description);
    }
}