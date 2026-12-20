package ch.qos.logback.core.pattern.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

// No mocks are required, but kept for consistency with the template
@ExtendWith(MockitoExtension.class)
class AsIsEscapeUtil_escape_Test {

    private AsIsEscapeUtil asIsEscapeUtil;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        asIsEscapeUtil = new AsIsEscapeUtil();
    }

    /**
     * Provider for the “Standard behavior” group.
     */
    private static Stream<Arguments> standardBehaviorProvider() {
        return Stream.of(// Typical case: non‑null escapeChars, empty buffer, normal character 'x'.
        arguments("abc", "", 'x', 0, "\\x", "Typical case"), // Buffer already contains data.
        arguments("", "pre", 'y', 5, "pre\\y", "Buffer with existing content"), // Next character is a backslash itself.
        arguments(null, "", '\\', 10, "\\\\", "Next character is a backslash"), // Unicode snowman character.
        arguments("xyz", "", '\u2603', 2, "\\☃", "Unicode snowman"));
    }

    /**
     * Provider for the “Special characters handling” group.
     */
    private static Stream<Arguments> specialCharactersProvider() {
        return Stream.of(arguments("any", "", '\n', 0, "\\\n", "Newline character"), arguments("any", "", '\r', 0, "\\\r", "Carriage return"), arguments("any", "", '\t', 0, "\\\t", "Tab character"), arguments("any", "", '\0', 0, "\\\0", "Null character"), arguments("any", "", '\uD83D', 0, "\\\uD83D", "High‑surrogate code unit"), arguments("any", "", '\uDE00', 0, "\\\uDE00", "Low‑surrogate code unit"), arguments("any", "", '\\', 0, "\\\\", "Backslash character"), arguments("any", "", '\"', 0, "\\\"", "Double‑quote character"), arguments("any", "", '\'', 0, "\\'", "Single‑quote character"));
    }

    /**
     * Provider for the “Boundary values and unused parameters” group.
     */
    private static Stream<Arguments> boundaryValuesProvider() {
        // Very long escapeChars string (1500 'a's)
        String longEscape = "a".repeat(1500);
        return Stream.of(arguments("ignore", "start", 'Z', Integer.MAX_VALUE, "start\\Z", "Pointer is Integer.MAX_VALUE"), arguments(longEscape, "", 'k', 0, "\\k", "Extremely long escapeChars string"), arguments("any", "path\\", 'n', 3, "path\\\\n", "Buffer already ends with a backslash"), arguments("", "", 'm', -100, "\\m", "Large negative pointer"));
    }

    /**
     * Provider for the “Error handling / edge cases” group where an exception is expected.
     */
    private static Stream<Arguments> errorHandlingProvider() {
        return Stream.of(// Null StringBuffer should cause NPE
        arguments("any", null, 'a', 0, NullPointerException.class, "Null StringBuffer should throw NPE"), // Null escapeChars but otherwise normal – should succeed
        arguments(null, "", 'b', -1, "\\b", "Null escapeChars with negative pointer"));
    }

    @Test
    @DisplayName("escape should prepend a backslash and the next character to the buffer")
    void escapeAddsBackslashAndNextChar() {
        // given
        // value is irrelevant for the current implementation
        String escapeChars = "any";
        StringBuffer buffer = new StringBuffer("prefix-");
        char nextChar = 'X';
        // also irrelevant for the current implementation
        int pointer = 123;
        // when
        asIsEscapeUtil.escape(escapeChars, buffer, nextChar, pointer);
        // then
        assertEquals("prefix-\\X", buffer.toString(), "The buffer should contain the original content followed by a backslash and the supplied character");
    }

    @Test
    @DisplayName("escape works correctly with an empty StringBuffer")
    void escapeWithEmptyBuffer() {
        // given
        String escapeChars = "";
        StringBuffer buffer = new StringBuffer();
        char nextChar = 'a';
        int pointer = 0;
        // when
        asIsEscapeUtil.escape(escapeChars, buffer, nextChar, pointer);
        // then
        assertEquals("\\a", buffer.toString(), "When the buffer is empty the result should be exactly a backslash followed by the next character");
    }

    @Test
    @DisplayName("escape ignores the escapeChars and pointer arguments")
    void escapeIgnoresUnusedParameters() {
        // given
        String escapeChars = "shouldBeIgnored";
        StringBuffer buffer = new StringBuffer();
        char nextChar = 'Z';
        // arbitrary value, should have no effect
        int pointer = -999;
        // when
        asIsEscapeUtil.escape(escapeChars, buffer, nextChar, pointer);
        // then
        assertEquals("\\Z", buffer.toString(), "The method should not be influenced by the escapeChars or pointer arguments");
    }

    @ParameterizedTest(name = "[{index}] {5}")
    @MethodSource("standardBehaviorProvider")
    void testStandardBehavior(String escapeChars, String bufContent, char next, int pointer, String expected, String description) {
        // given
        StringBuffer buffer = new StringBuffer(bufContent);
        // when
        asIsEscapeUtil.escape(escapeChars, buffer, next, pointer);
        // then
        assertEquals(expected, buffer.toString(), () -> "Failed for case: " + description);
    }

    @ParameterizedTest(name = "[{index}] {5}")
    @MethodSource("specialCharactersProvider")
    void testSpecialCharacters(String escapeChars, String bufContent, char next, int pointer, String expected, String description) {
        // given
        StringBuffer buffer = new StringBuffer(bufContent);
        // when
        asIsEscapeUtil.escape(escapeChars, buffer, next, pointer);
        // then
        assertEquals(expected, buffer.toString(), () -> "Failed for special character case: " + description);
    }

    @ParameterizedTest(name = "[{index}] {5}")
    @MethodSource("boundaryValuesProvider")
    void testBoundaryValues(String escapeChars, String bufContent, char next, int pointer, String expected, String description) {
        // given
        StringBuffer buffer = new StringBuffer(bufContent);
        // when
        asIsEscapeUtil.escape(escapeChars, buffer, next, pointer);
        // then
        assertEquals(expected, buffer.toString(), () -> "Failed for boundary case: " + description);
    }

    @ParameterizedTest(name = "[{index}] {5}")
    @MethodSource("errorHandlingProvider")
    void testErrorHandling(String escapeChars, StringBuffer buffer, char next, int pointer, Object expectedOrException, String description) {
        if (expectedOrException instanceof Class && ((Class<?>) expectedOrException).equals(NullPointerException.class)) {
            // Expecting an exception
            assertThrows(NullPointerException.class, () -> asIsEscapeUtil.escape(escapeChars, buffer, next, pointer), () -> "Expected NullPointerException for case: " + description);
        } else {
            // Expecting a normal result
            String expected = (String) expectedOrException;
            // when
            asIsEscapeUtil.escape(escapeChars, buffer, next, pointer);
            // then
            assertEquals(expected, buffer.toString(), () -> "Failed for case: " + description);
        }
    }
}
