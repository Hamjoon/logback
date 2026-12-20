package ch.qos.logback.core.pattern.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class AsIsEscapeUtil_escape_Test {

    private static AsIsEscapeUtil util;

    /**
     * A minimal {@link java.lang.StringBuffer} subclass that can be instructed to throw
     * a {@link RuntimeException} on either the first or the second call to
     * {@code append}. This allows us to test that {@code AsIsEscapeUtil.escape}
     * does not swallow exceptions from the underlying buffer.
     */
//     private static class ThrowingStringBuffer extends java.lang.StringBuffer {

        private final boolean throwOnFirst;

        private final boolean throwOnSecond;

        private int appendCount = 0;

        ThrowingStringBuffer(boolean throwOnFirst, boolean throwOnSecond) {
            super();
            this.throwOnFirst = throwOnFirst;
            this.throwOnSecond = throwOnSecond;
        }

        @Override
        public synchronized java.lang.StringBuffer append(char c) {
            appendCount++;
            if (appendCount == 1 && throwOnFirst) {
                throw new RuntimeException("first append");
            }
            if (appendCount == 2 && throwOnSecond) {
                throw new RuntimeException("second append");
            }
            return super.append(c);
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // No external resources to initialise.
        util = new AsIsEscapeUtil();
    }

    /**
     * Supplies all cases that can be expressed as a simple invocation of
     * {@link AsIsEscapeUtil#escape(String, StringBuffer, char, int)}.
     */
    private static Stream<Arguments> standardBehaviorProvider() {
        return Stream.of(// ---- Standard behavior -------------------------------------------------
        Arguments.of("abc", "", 'x', 0, "\\x", "Empty buffer → backslash + 'x'"), Arguments.of(null, "", 'y', 5, "\\y", "Null escapeChars ignored"), Arguments.of("any", "pre", '\\', 10, "pre\\\\", "Existing content + backslash as next char"), Arguments.of("", "", '\u2603', -1, "\\\u2603", "Unicode snowman as next character"), Arguments.of("xyz", "", 'A', Integer.MAX_VALUE, "\\A", "Very large pointer value ignored"), // ---- Buffer with existing content --------------------------------------
        Arguments.of("ignore", "start", 'b', 0, "start\\b", "Non‑empty buffer, normal character"), Arguments.of("any", "data", '\n', 123, "data\\\n", "Next character is a newline"), Arguments.of("xyz", "unicode", '\u20AC', -5, "unicode\\€", "Unicode Euro sign as next character"), // ---- EscapeChars variations (implementation ignores them) -------------
        Arguments.of("   ", "", 'z', 0, "\\z", "EscapeChars consisting only of spaces"), Arguments.of("\t\r\n", "", 'k', 0, "\\k", "EscapeChars containing control characters"), // ---- Pointer extreme values with non‑empty buffer ----------------------
        Arguments.of("abc", "p", 'q', Integer.MIN_VALUE, "p\\q", "Pointer = Integer.MIN_VALUE, buffer non‑empty"));
    }

    @Test
    void escape_AppendsBackslashAndNextChar_ToEmptyBuffer() {
        // given
        String escapeChars = "any";
        StringBuffer buf = new StringBuffer();
        char next = 'a';
        int pointer = 0;
        // when
        util.escape(escapeChars, buf, next, pointer);
        // then
        assertEquals("\\a", buf.toString(), "Buffer should contain a backslash followed by the supplied character");
    }

    @Test
    void escape_AppendsBackslashAndNextChar_ToNonEmptyBuffer() {
        // given
        String escapeChars = "ignore";
        StringBuffer buf = new StringBuffer("prefix");
        char next = 'b';
        int pointer = 42;
        // when
        util.escape(escapeChars, buf, next, pointer);
        // then
        assertEquals("prefix\\b", buf.toString(), "Existing content must be preserved and the escape sequence appended");
    }

    @Test
    void escape_IgnoresEscapeCharsAndPointerParameters() {
        // given
        // deliberately null to prove it is ignored
        String escapeChars = null;
        StringBuffer buf = new StringBuffer();
        char next = 'z';
        // arbitrary value, also ignored
        int pointer = -999;
        // when
        util.escape(escapeChars, buf, next, pointer);
        // then
        assertEquals("\\z", buf.toString(), "Method should not depend on escapeChars or pointer values");
    }

    @Test
    void escape_WithNextCharBeingBackslash() {
        // given
        StringBuffer buf = new StringBuffer();
        char next = '\\';
        int pointer = 1;
        String escapeChars = "x";
        // when
        util.escape(escapeChars, buf, next, pointer);
        // then
        // First backslash from the method, second backslash is the 'next' character.
        assertEquals("\\\\", buf.toString(), "Two backslashes should be present when next character is a backslash");
    }

    /**
     * Test the normal behaviour of {@code escape} – a back‑slash followed by
     * the supplied {@code next} character is appended to the buffer,
     * regardless of {@code escapeChars} or {@code pointer}.
     */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("standardBehaviorProvider")
    void escape_StandardBehavior(String escapeChars, String initialContent, char next, int pointer, String expected, String description) {
        // given
        StringBuffer buf = initialContent == null ? null : new StringBuffer(initialContent);
        // when / then
        if (buf == null) {
            // The JSON test suite expects a NPE when the buffer itself is null.
            assertThrows(NullPointerException.class, () -> util.escape(escapeChars, buf, next, pointer), "A null StringBuffer should cause NullPointerException");
        } else {
            util.escape(escapeChars, buf, next, pointer);
            assertEquals(expected, buf.toString(), description);
        }
    }

    @Test
    void escape_MultipleSuccessiveCallsOnSameBuffer() {
        // first call – empty buffer
        StringBuffer buf = new StringBuffer();
        util.escape("any", buf, 'a', 0);
        assertEquals("\\a", buf.toString(), "First call should produce \"\\a\"");
        // second call – reuse the same buffer
        util.escape("any", buf, 'b', 0);
        assertEquals("\\a\\b", buf.toString(), "Second call should append \"\\b\"");
    }

    /**
     * Verify that a {@link RuntimeException} thrown by a custom {@link StringBuffer}
     * implementation is propagated unchanged.
     */
    @Test
    void escape_CustomStringBufferThrowsOnFirstAppend() {
        StringBuffer buf = Mockito.mock(StringBuffer.class);
        // Throw on the first append (backslash)
        Mockito.doThrow(new RuntimeException("first append")).when(buf).append('\\');
        RuntimeException ex = assertThrows(RuntimeException.class, () -> util.escape("any", buf, 'x', 0), "Exception from first append must be propagated");
        assertEquals("first append", ex.getMessage());
    }

    /**
     * Verify that a {@link RuntimeException} thrown on the second append
     * (the {@code next} character) is also propagated.
     */
    @Test
    void escape_CustomStringBufferThrowsOnSecondAppend() {
        StringBuffer real = new StringBuffer();
        StringBuffer buf = Mockito.spy(real);
        // Throw when the second character (the supplied 'next' char) is appended.
        Mockito.doThrow(new RuntimeException("second append")).when(buf).append('y');
        RuntimeException ex = assertThrows(RuntimeException.class, () -> util.escape("any", buf, 'y', 0), "Exception from second append must be propagated");
        assertEquals("second append", ex.getMessage());
    }
}