package ch.qos.logback.core.pattern.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

// Mockito not strictly required but kept from template
@ExtendWith(MockitoExtension.class)
class RestrictedEscapeUtil_escape_Test {

    private RestrictedEscapeUtil restrictedEscapeUtil;

    @BeforeEach
    void setupBeforeEach() {
        restrictedEscapeUtil = new RestrictedEscapeUtil();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up instance reference
        restrictedEscapeUtil = null;
    }

    private static Stream<Arguments> escapeCharPresentProvider() {
        return Stream.of(// case 1 – empty buffer, char 'a' allowed
        Arguments.of("abc", "", 'a', 0, "a"), // case 2 – buffer already contains data, char 'z' allowed
        Arguments.of("xyz", "pre", 'z', 5, "prez"), // case 3 – backslash itself is allowed
        Arguments.of("\\", "", '\\', 2, "\\"));
    }

    private static Stream<Arguments> escapeCharAbsentProvider() {
        return Stream.of(// case 1 – simple disallowed character
        Arguments.of("abc", "", 'd', 0, "\\d"), // case 2 – empty escapeChars means everything is disallowed
        Arguments.of("", "", 'x', 3, "\\x"), // case 3 – backslash not allowed, should become double backslash
        Arguments.of("abc", "init", '\\', 1, "init\\\\"));
    }

    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(// escapeChars is null
        Arguments.of(null, new StringBuffer(), 'a', 0), // buf is null
        Arguments.of("abc", null, 'a', 0));
    }

    @Test
    void escape_whenNextCharIsInEscapeChars_itAppendsCharOnly() {
        // given
        String escapeChars = "ab%";
        StringBuffer buf = new StringBuffer();
        char next = 'a';
        // pointer value is irrelevant for current implementation
        int pointer = 0;
        // when
        restrictedEscapeUtil.escape(escapeChars, buf, next, pointer);
        // then
        assertEquals("a", buf.toString(), "When the character is listed in escapeChars it should be appended without a preceding backslash.");
    }

    @Test
    void escape_whenNextCharIsNotInEscapeChars_itPrependsBackslash() {
        // given
        String escapeChars = "ab%";
        StringBuffer buf = new StringBuffer();
        char next = 'c';
        // arbitrary, not used by the method
        int pointer = 5;
        // when
        restrictedEscapeUtil.escape(escapeChars, buf, next, pointer);
        // then
        assertEquals("\\c", buf.toString(), "When the character is NOT listed in escapeChars it should be escaped with a leading backslash.");
    }

    @Test
    void escape_withEmptyEscapeChars_alwaysEscapes() {
        // given
        String escapeChars = "";
        StringBuffer buf = new StringBuffer();
        char next = 'x';
        int pointer = 2;
        // when
        restrictedEscapeUtil.escape(escapeChars, buf, next, pointer);
        // then
        assertEquals("\\x", buf.toString(), "With an empty escapeChars string every character must be escaped.");
    }

    @Test
    void escape_whenEscapeCharsContainsSpecialRegexChars_itBehavesCorrectly() {
        // given
        // a set of characters that are special in regex
        String escapeChars = ".^$*+?{}[]\\|()";
        StringBuffer buf = new StringBuffer();
        char next = '*';
        int pointer = 1;
        // when
        restrictedEscapeUtil.escape(escapeChars, buf, next, pointer);
        // then
        assertEquals("*", buf.toString(), "Special regex characters should be treated like any other character in escapeChars.");
    }

    /**
     * Cases where {@code next} is present in {@code escapeChars}.
     * The method should simply append the character without a preceding backslash.
     */
    @ParameterizedTest(name = "[{index}] escapeChars=''{0}'', initialBuf=''{1}'', next=''{2}'' → expected=''{3}''")
    @MethodSource("escapeCharPresentProvider")
    void escape_whenNextCharInEscapeChars_parameterized(String escapeChars, String initialBuf, char next, int pointer, String expectedBufContent) {
        // given
        StringBuffer buf = new StringBuffer(initialBuf);
        // when
        restrictedEscapeUtil.escape(escapeChars, buf, next, pointer);
        // then
        assertEquals(expectedBufContent, buf.toString(), "The character should be appended directly when it is allowed.");
    }

    /**
     * Cases where {@code next} is NOT present in {@code escapeChars}.
     * The method must prepend a backslash before appending the character.
     */
    @ParameterizedTest(name = "[{index}] escapeChars=''{0}'', initialBuf=''{1}'', next=''{2}'' → expected=''{3}''")
    @MethodSource("escapeCharAbsentProvider")
    void escape_whenNextCharNotInEscapeChars_parameterized(String escapeChars, String initialBuf, char next, int pointer, String expectedBufContent) {
        // given
        StringBuffer buf = new StringBuffer(initialBuf);
        // when
        restrictedEscapeUtil.escape(escapeChars, buf, next, pointer);
        // then
        assertEquals(expectedBufContent, buf.toString(), "A backslash should be added when the character is not allowed.");
    }

    /**
     * Invalid input scenarios – the method should throw {@link NullPointerException}
     * when either {@code escapeChars} or {@code buf} is {@code null}.
     */
    @ParameterizedTest(name = "[{index}] escapeChars={0}, buf={1}")
    @MethodSource("invalidInputProvider")
    void escape_invalidInputs_throwsNPE(String escapeChars, StringBuffer buf, char next, int pointer) {
        // when / then
        assertThrows(NullPointerException.class, () -> restrictedEscapeUtil.escape(escapeChars, buf, next, pointer), "A NullPointerException is expected when a required argument is null.");
    }
}