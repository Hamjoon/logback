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

@ExtendWith(MockitoExtension.class)
class AsIsEscapeUtil_escape_Test {

    private AsIsEscapeUtil util;

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate the class under test before each test.
        util = new AsIsEscapeUtil();
    }

    /**
     * Supplies the arguments for {@link #escapeMethodTests}.
     *
     * The data mirrors the JSON test cases provided in the task description.
     *
     * @return a stream of {@link Arguments}
     */
    static Stream<Arguments> escapeMethodProvider() {
        return Stream.of(// 1. Empty buffer, normal next character 'a', non‑null escapeChars.
        arguments("abc", "", 'a', 5, "\\a"), // 2. Buffer already contains "pre", next character is a backslash.
        // Expected result: "pre" + "\" + "\" = "pre\\\" (two backslashes in the string).
        arguments(null, "pre", '\\', -1, "pre\\\\"), // 3. Unicode character (snowman) as next; pointer is max int.
        arguments("", "", '\u2603', Integer.MAX_VALUE, "\\\u2603"), // 4. Very long escapeChars string – should have no effect.
        arguments("veryLongEscapeStringThatIsIrrelevantToLogic", "", 'Z', 0, "\\Z"), // 5. Null StringBuffer – must throw NullPointerException.
        arguments("any", null, 'x', 0, NullPointerException.class), // 6. Buffer already contains text; method should append backslash and digit.
        arguments(null, "initial", '9', 12345, "initial\\9"));
    }

    @Test
    void escape_appendsBackslashAndNextChar_givenNonEmptyEscapeChars() {
        // given
        String escapeChars = "abc";
        StringBuffer buf = new StringBuffer("prefix");
        char next = 'X';
        // value is irrelevant for this implementation
        int pointer = 10;
        // when
        util.escape(escapeChars, buf, next, pointer);
        // then
        assertEquals("prefix\\X", buf.toString(), "The buffer should contain the original content followed by a backslash and the 'next' character.");
    }

    @Test
    void escape_appendsBackslashAndNextChar_givenNullEscapeChars() {
        // given
        // allowed because the method does not dereference it
        String escapeChars = null;
        StringBuffer buf = new StringBuffer();
        char next = 'y';
        int pointer = 0;
        // when
        util.escape(escapeChars, buf, next, pointer);
        // then
        assertEquals("\\y", buf.toString(), "Even when escapeChars is null, the method should still append a backslash and the 'next' character.");
    }

    @Test
    void escape_appendsBackslashAndNextChar_givenSpecialCharacter() {
        // given
        String escapeChars = "";
        StringBuffer buf = new StringBuffer();
        // a backslash itself
        char next = '\\';
        int pointer = 1;
        // when
        util.escape(escapeChars, buf, next, pointer);
        // then
        assertEquals("\\\\", buf.toString(), "The method should correctly handle a backslash as the 'next' character.");
    }

    /**
     * Parameterized test that executes all cases described in the JSON
     * test specification (group: {@code escapeMethodTests}).
     *
     * @param escapeChars the string passed as the first argument (may be {@code null})
     * @param initialBuf  the initial content of the {@link StringBuffer} (may be {@code null})
     * @param next        the character that should be appended after a backslash
     * @param pointer     an integer that is ignored by the implementation
     * @param expected    either the expected resulting string or the expected exception class
     */
    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("escapeMethodProvider")
    void escapeMethodTests(String escapeChars, String initialBuf, char next, int pointer, Object expected) {
        // Arrange
        StringBuffer buf = initialBuf == null ? null : new StringBuffer(initialBuf);
        // Act & Assert
        if (expected instanceof Class) {
            // Expected an exception (currently only NullPointerException for a null buffer)
            Class<? extends Throwable> exceptionClass = (Class<? extends Throwable>) expected;
            assertThrows(exceptionClass, () -> util.escape(escapeChars, buf, next, pointer), "Calling escape with a null StringBuffer should throw " + exceptionClass.getSimpleName());
        } else {
            // Expected a normal result string
            util.escape(escapeChars, buf, next, pointer);
            assertEquals(expected, buf.toString(), () -> "After escape the buffer content should be \"" + expected + "\"");
        }
    }
}
