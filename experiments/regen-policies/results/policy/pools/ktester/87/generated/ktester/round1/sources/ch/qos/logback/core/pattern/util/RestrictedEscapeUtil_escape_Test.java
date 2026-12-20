package ch.qos.logback.core.pattern.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RestrictedEscapeUtil_escape_Test {

    private RestrictedEscapeUtil escapeUtil;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
        escapeUtil = new RestrictedEscapeUtil();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        escapeUtil = null;
    }

    static Stream<Arguments> escapeCharPresentProvider() {
        return Stream.of(arguments("abc", "start-", 'b', 0, "start-b", "The character 'b' is contained in escapeChars, so it should be appended to the buffer without a preceding backslash."), arguments("xyz", "", 'x', 5, "x", "Even when the pointer value is non‑zero, it is ignored. The character 'x' is in escapeChars, so only 'x' is appended."), arguments("\\", "prefix", '\\', 0, "prefix\\", "When escapeChars contains a backslash and next is a backslash, the method should append the character without an extra backslash."), arguments("πρσ", "", 'π', 0, "π", "A Unicode character that is listed in escapeChars should be appended directly, without a preceding backslash."), arguments("aaab", "", 'a', 0, "a", "Having duplicate characters in escapeChars does not affect the result; 'a' is found and appended without a backslash."), arguments(" \t", "", ' ', 0, " ", "A space character listed in escapeChars should be appended directly, without escaping."));
    }

    static Stream<Arguments> escapeCharAbsentProvider() {
        return Stream.of(arguments("abc", "", 'd', 0, "\\d", "The character 'd' is not in escapeChars, therefore the method should prepend a backslash before appending 'd'."), arguments("", "pre", 'e', 10, "pre\\e", "An empty escapeChars string means no character can match; the method must escape the next character with a backslash."), arguments("abc", "", '\\', 0, "\\\\", "When escapeChars does not contain a backslash, the method must prepend a backslash, resulting in a double backslash in the output."), arguments("abc", "", 'Ω', 0, "\\Ω", "A Unicode character not present in escapeChars must be escaped with a backslash."), arguments("a", "neg", 'b', -5, "neg\\b", "The pointer argument is negative but the method ignores it; since 'b' is not in escapeChars, it is escaped."), arguments("b", "", 'b', 999999, "b", "Even with an extremely large pointer, the method only checks escapeChars; 'b' is present, so it is appended directly."), arguments("", "init", 'x', 0, "init\\x", "Even when the buffer already contains text, an empty escapeChars forces the next character to be escaped."), arguments("", "", '\\', 0, "\\\\", "When escapeChars is empty, any character—including a backslash—must be escaped, resulting in two backslashes."));
    }

    static Stream<Arguments> nullOrInvalidParamsProvider() {
        return Stream.of(arguments(null, new StringBuffer(), 'a', 0, "If escapeChars is null, calling indexOf on it throws a NullPointerException."), arguments("a", null, 'a', 0, "If the StringBuffer argument is null, attempting to append to it results in a NullPointerException."));
    }

    @Test
    @DisplayName("When next character is in escapeChars, it is appended without a preceding backslash")
    void shouldAppendCharWhenInEscapeChars() {
        // given
        String escapeChars = "abc%";
        StringBuffer buf = new StringBuffer("prefix-");
        char next = '%';
        // pointer is not used by the implementation
        int pointer = 0;
        // when
        escapeUtil.escape(escapeChars, buf, next, pointer);
        // then
        assertEquals("prefix-%", buf.toString(), "The buffer should contain the original character because it is allowed to be escaped");
    }

    @Test
    @DisplayName("When next character is NOT in escapeChars, a backslash and the character are appended")
    void shouldPrependBackslashWhenCharNotInEscapeChars() {
        // given
        String escapeChars = "abc%";
        StringBuffer buf = new StringBuffer("start");
        char next = 'x';
        // arbitrary, not used
        int pointer = 42;
        // when
        escapeUtil.escape(escapeChars, buf, next, pointer);
        // then
        assertEquals("start\\x", buf.toString(), "The buffer should contain a backslash followed by the original character");
    }

    @Test
    @DisplayName("When escapeChars is empty, any character is treated as non‑escaped")
    void emptyEscapeCharsTreatsAllCharsAsNonEscaped() {
        // given
        String escapeChars = "";
        StringBuffer buf = new StringBuffer();
        char next = 'Z';
        int pointer = -1;
        // when
        escapeUtil.escape(escapeChars, buf, next, pointer);
        // then
        assertEquals("\\Z", buf.toString(), "With no escape characters defined, the method must always prepend a backslash");
    }

    @Test
    @DisplayName("When escapeChars contains the character itself, only the character is appended")
    void escapeCharsContainingOnlyTheNextChar() {
        // given
        String escapeChars = "x";
        StringBuffer buf = new StringBuffer();
        char next = 'x';
        int pointer = 5;
        // when
        escapeUtil.escape(escapeChars, buf, next, pointer);
        // then
        assertEquals("x", buf.toString(), "The character is part of escapeChars, so no backslash should be added");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("escapeCharPresentProvider")
    @DisplayName("Escape character present – character should be appended without backslash")
    void escapeCharPresent(String escapeChars, String initialBuf, char next, int pointer, String expected, String description) {
        StringBuffer buf = new StringBuffer(initialBuf);
        escapeUtil.escape(escapeChars, buf, next, pointer);
        assertEquals(expected, buf.toString(), description);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("escapeCharAbsentProvider")
    @DisplayName("Escape character absent – character should be escaped with a backslash")
    void escapeCharAbsent(String escapeChars, String initialBuf, char next, int pointer, String expected, String description) {
        StringBuffer buf = new StringBuffer(initialBuf);
        escapeUtil.escape(escapeChars, buf, next, pointer);
        assertEquals(expected, buf.toString(), description);
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("nullOrInvalidParamsProvider")
    @DisplayName("Null or invalid parameters – method should throw NullPointerException")
    void nullOrInvalidParameters(String escapeChars, StringBuffer buf, char next, int pointer, String description) {
        Executable executable = () -> escapeUtil.escape(escapeChars, buf, next, pointer);
        assertThrows(NullPointerException.class, executable, description);
    }
}