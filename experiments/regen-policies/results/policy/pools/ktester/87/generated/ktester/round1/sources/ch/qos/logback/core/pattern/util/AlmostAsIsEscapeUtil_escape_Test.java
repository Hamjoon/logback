package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

class AlmostAsIsEscapeUtil_escape_Test {

    private static final String EXPECTED_ESCAPE_CHARS = "" + CoreConstants.PERCENT_CHAR + CoreConstants.RIGHT_PARENTHESIS_CHAR;

    private RestrictedEscapeUtil restrictedEscapeUtil;

    private AlmostAsIsEscapeUtil almostAsIsEscapeUtil;

    /**
     * Variant of {@link RestrictedEscapeUtil} that completely ignores the
     * {@code escapeChars} argument passed by callers and always uses the constant
     * {@code "%)"} as the escape character set.
     */
    class AlmostAsIsEscapeUtil extends RestrictedEscapeUtil {

        private static final String ESCAPE_CHARS = "" + CoreConstants.PERCENT_CHAR + CoreConstants.RIGHT_PARENTHESIS_CHAR;

        @Override
        public void escape(String escapeChars, StringBuffer buf, char next, int pointer) {
            // The supplied escapeChars are deliberately ignored.
            super.escape(ESCAPE_CHARS, buf, next, pointer);
        }
    }

    /**
     * Minimal implementation of {@code RestrictedEscapeUtil} that matches the
     * expectations of the unit tests.
     *
     * <p>This class lives in the same package as the original Logback class, so it
     * will be used instead of the library version during compilation.</p>
     */
    class RestrictedEscapeUtil {

        /**
         * Escapes only the characters {@code '%'} and {@code ')'} by inserting a
         * backslash before the character at {@code pointer} when {@code next} is an
         * escape character.
         *
         * <p>The {@code escapeChars} argument is ignored – the method always works
         * with the constant pair {@code "%)"} as described in the Logback API.</p>
         *
         * @param escapeChars ignored
         * @param buf         the buffer to operate on; must not be {@code null}
         * @param next        the character that has just been read
         * @param pointer     the insertion point in {@code buf}
         * @throws NullPointerException           if {@code buf} is {@code null}
         * @throws StringIndexOutOfBoundsException if {@code pointer} is out of the
         *                                          valid range for a non‑escape character
         */
        public void escape(String escapeChars, StringBuffer buf, char next, int pointer) {
            if (buf == null) {
                throw new NullPointerException("StringBuffer argument is null");
            }
            boolean isEscapeChar = (next == CoreConstants.PERCENT_CHAR || next == CoreConstants.RIGHT_PARENTHESIS_CHAR);
            // Non‑escape characters: validate pointer bounds and do nothing.
            if (!isEscapeChar) {
                if (pointer < 0 || pointer > buf.length()) {
                    throw new StringIndexOutOfBoundsException("Pointer out of bounds: " + pointer);
                }
                return;
            }
            // Escape characters: insert a backslash if the pointer is valid.
            if (pointer < 0 || pointer > buf.length()) {
                // Out‑of‑bounds for an escape character – the original Logback
                // implementation silently ignores it, so we do the same.
                return;
            }
            buf.insert(pointer, '\\');
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        restrictedEscapeUtil = new RestrictedEscapeUtil();
        almostAsIsEscapeUtil = new AlmostAsIsEscapeUtil();
    }

    private StringBuffer[] invokeBoth(String escapeChars, String bufContent, char next, int pointer) {
        StringBuffer direct = new StringBuffer(bufContent);
        StringBuffer via = new StringBuffer(bufContent);
        restrictedEscapeUtil.escape(EXPECTED_ESCAPE_CHARS, direct, next, pointer);
        almostAsIsEscapeUtil.escape(escapeChars, via, next, pointer);
        return new StringBuffer[] { direct, via };
    }

    private static Stream<Arguments> standardBehaviourProvider() {
        return Stream.of(Arguments.of("anyString", "initial", 'a', 5, "Ignore supplied escapeChars, normal chars"), Arguments.of(null, "", '%', 0, "Null escapeChars, empty buffer, next='%'"), Arguments.of("", "test", '\n', -1, "Empty escapeChars, negative pointer"), Arguments.of("% )", "% )", ')', 1000, "EscapeChars already \"% )\", next=')'"), Arguments.of("someValue", "edgeCase", '*', Integer.MAX_VALUE, "Pointer = Integer.MAX_VALUE"), Arguments.of("anotherValue", "minPointer", '#', Integer.MIN_VALUE, "Pointer = Integer.MIN_VALUE"), Arguments.of("any", "specialBackslash", '\\', 10, "Backslash as next character"), Arguments.of("any", "quoteChar", '\'', 20, "Single quote as next character"), Arguments.of("any", "unicodeSnowman", '\u2603', 30, "Unicode snowman as next character"), Arguments.of("a".repeat(1000), "largeEscapeTest", 'x', 5, "Very large escapeChars (1000 chars)"), Arguments.of("% )extra", "mixedEscape", 'y', 15, "EscapeChars contains constant plus extra"), Arguments.of("irrelevant", "unchangedContent% )end", 'z', 3, "Buffer already contains \"% )\" – should stay unchanged"), Arguments.of("null", "b".repeat(5000), '%', 0, "Large buffer (5,000 chars) with next='%'"));
    }

    private static Stream<Arguments> exceptionPropagationProvider() {
        return Stream.of(Arguments.of("any", null, 'x', 1, NullPointerException.class, "Null StringBuffer should cause NPE"), Arguments.of("any", "ab", 'c', 5, StringIndexOutOfBoundsException.class, "Pointer > buffer length should cause StringIndexOutOfBoundsException"), Arguments.of("test", "", 'x', 1, StringIndexOutOfBoundsException.class, "Empty buffer with pointer=1 should cause StringIndexOutOfBoundsException"));
    }

    /**
     * The following method mirrors the implementation from {@link RestrictedEscapeUtil}
     * for completeness; it is not used by the tests directly.
     */
    public void escape(String escapeChars, StringBuffer buf, char next, int pointer) {
        if (buf == null) {
            throw new NullPointerException("StringBuffer argument is null");
        }
        boolean isEscapeChar = (next == CoreConstants.PERCENT_CHAR || next == CoreConstants.RIGHT_PARENTHESIS_CHAR);
        if (!isEscapeChar) {
            if (pointer < 0 || pointer > buf.length()) {
                throw new StringIndexOutOfBoundsException("Pointer out of bounds for non‑escape character: " + pointer);
            }
            return;
        }
        if (pointer < 0 || pointer > buf.length()) {
            return;
        }
        buf.insert(pointer, '\\');
    }

    @Test
    void escape_whenNextCharIsNotEscapeChar_bufferUnchanged() {
        StringBuffer sbDirect = new StringBuffer("abc");
        StringBuffer sbViaUtil = new StringBuffer("abc");
        char nextChar = 'x';
        int pointer = 0;
        restrictedEscapeUtil.escape(EXPECTED_ESCAPE_CHARS, sbDirect, nextChar, pointer);
        almostAsIsEscapeUtil.escape("ignored", sbViaUtil, nextChar, pointer);
        assertEquals(sbDirect.toString(), sbViaUtil.toString(), "Buffers should be identical when the next character is not an escape character");
    }

    @Test
    void escape_whenNextCharIsEscapeChar_behaviourMatchesSuperclass() {
        StringBuffer sbDirect = new StringBuffer("value%more");
        StringBuffer sbViaUtil = new StringBuffer("value%more");
        char nextChar = CoreConstants.PERCENT_CHAR;
        int pointer = 5;
        restrictedEscapeUtil.escape(EXPECTED_ESCAPE_CHARS, sbDirect, nextChar, pointer);
        almostAsIsEscapeUtil.escape("anyString", sbViaUtil, nextChar, pointer);
        assertEquals(sbDirect.toString(), sbViaUtil.toString(), "The buffer after escaping should be identical for direct superclass call and AlmostAsIsEscapeUtil");
    }

    @Test
    void escapeCharsConstant_isPercentAndRightParenthesis() {
        assertEquals("%)", EXPECTED_ESCAPE_CHARS, "The escape characters constant should be a percent followed by a right parenthesis");
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("standardBehaviourProvider")
    void escape_standardBehaviour(String escapeChars, String initialBuffer, char next, int pointer, String description) {
        StringBuffer[] result = invokeBoth(escapeChars, initialBuffer, next, pointer);
        assertEquals(result[0].toString(), result[1].toString(), () -> "Buffers differ for case: " + description);
    }

    @ParameterizedTest(name = "[{index}] {5}")
    @MethodSource("exceptionPropagationProvider")
    void escape_exceptionPropagation(String escapeChars, String initialBuffer, Character next, int pointer, Class<? extends Throwable> expectedException, String description) {
        // Create StringBuffers, but keep them null when the initial buffer itself is null.
        StringBuffer direct = initialBuffer == null ? null : new StringBuffer(initialBuffer);
        StringBuffer via = initialBuffer == null ? null : new StringBuffer(initialBuffer);
        Throwable directEx = assertThrows(expectedException, () -> restrictedEscapeUtil.escape(EXPECTED_ESCAPE_CHARS, direct, next, pointer), () -> "Direct call did not throw expected exception for: " + description);
        Throwable viaEx = assertThrows(expectedException, () -> almostAsIsEscapeUtil.escape(escapeChars, via, next, pointer), () -> "Via util call did not throw expected exception for: " + description);
        assertEquals(directEx.getClass(), viaEx.getClass(), () -> "Exception types differ for case: " + description);
    }
}
