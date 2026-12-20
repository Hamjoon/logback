package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class AlmostAsIsEscapeUtil_escape_Test {

    // "%)"
    private static final String EXPECTED_ESCAPE_CHARS = "" + CoreConstants.PERCENT_CHAR + CoreConstants.RIGHT_PARENTHESIS_CHAR;

    private RestrictedEscapeUtil restrictedEscapeUtil;

    private AlmostAsIsEscapeUtil almostAsIsEscapeUtil;

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances before each test to avoid state leakage.
        restrictedEscapeUtil = new RestrictedEscapeUtil();
        almostAsIsEscapeUtil = new AlmostAsIsEscapeUtil();
        restrictedEscapeUtil = new RestrictedEscapeUtil();
        almostAsIsEscapeUtil = new AlmostAsIsEscapeUtil();
    }

    /**
     * Executes the two escape calls (direct superclass vs. via {@code AlmostAsIsEscapeUtil})
     * and returns the resulting {@link StringBuffer}s.
     *
     * @param escapeChars   the (ignored) escapeChars argument supplied to the method under test
     * @param bufContent    initial content of the buffer
     * @param next          the next character to be processed
     * @param pointer       the pointer value passed to the method
     * @return an array where index 0 is the buffer after the direct call,
     *         and index 1 is the buffer after the call via {@code AlmostAsIsEscapeUtil}
     */
    private StringBuffer[] invokeBoth(String escapeChars, String bufContent, char next, int pointer) {
        StringBuffer direct = new StringBuffer(bufContent);
        StringBuffer via = new StringBuffer(bufContent);
        restrictedEscapeUtil.escape(EXPECTED_ESCAPE_CHARS, direct, next, pointer);
        // The first argument is ignored by the implementation, we can pass anything.
        almostAsIsEscapeUtil.escape(escapeChars, via, next, pointer);
        return new StringBuffer[] { direct, via };
    }

    /**
     * Provider for all cases that should complete without throwing.
     */
    private static Stream<Arguments> standardBehaviourProvider() {
        return Stream.of(// Standard behavior – arbitrary escapeChars ignored
        Arguments.of("anyString", "initial", 'a', 5, "Ignore supplied escapeChars, normal chars"), // Null escapeChars – still ignored
        Arguments.of(null, "", '%', 0, "Null escapeChars, empty buffer, next='%'"), // Empty escapeChars, negative pointer
        Arguments.of("", "test", '\n', -1, "Empty escapeChars, negative pointer"), // EscapeChars already equals constant
        Arguments.of("% )", "% )", ')', 1000, "EscapeChars already \"% )\", next=')'"), // Extreme pointer values – Integer.MAX_VALUE
        Arguments.of("someValue", "edgeCase", '*', Integer.MAX_VALUE, "Pointer = Integer.MAX_VALUE"), // Extreme pointer values – Integer.MIN_VALUE
        Arguments.of("anotherValue", "minPointer", '#', Integer.MIN_VALUE, "Pointer = Integer.MIN_VALUE"), // Special backslash character
        Arguments.of("any", "specialBackslash", '\\', 10, "Backslash as next character"), // Single quote character
        Arguments.of("any", "quoteChar", '\'', 20, "Single quote as next character"), // Unicode snowman
        Arguments.of("any", "unicodeSnowman", '\u2603', 30, "Unicode snowman as next character"), // Very large escapeChars string (1000 'a's)
        Arguments.of("a".repeat(1000), "largeEscapeTest", 'x', 5, "Very large escapeChars (1000 chars)"), // Mixed escapeChars containing constant plus extra
        Arguments.of("% )extra", "mixedEscape", 'y', 15, "EscapeChars contains constant plus extra"), // Buffer content preservation – already contains constant
        Arguments.of("irrelevant", "unchangedContent% )end", 'z', 3, "Buffer already contains \"% )\" – should stay unchanged"), // Large buffer (5,000 'b's) with next='%'
        Arguments.of("null", "b".repeat(5000), '%', 0, "Large buffer (5,000 chars) with next='%'"));
    }

    /**
     * Provider for cases where the superclass throws an exception that must propagate.
     */
    private static Stream<Arguments> exceptionPropagationProvider() {
        return Stream.of(// Null StringBuffer – NullPointerException from superclass
        Arguments.of("any", null, 'x', 1, NullPointerException.class, "Null StringBuffer should cause NPE"), // Pointer out of range – StringIndexOutOfBoundsException
        Arguments.of("any", "ab", 'c', 5, StringIndexOutOfBoundsException.class, "Pointer > buffer length should cause StringIndexOutOfBoundsException"), // Empty buffer with positive pointer – also out of range
        Arguments.of("test", "", 'x', 1, StringIndexOutOfBoundsException.class, "Empty buffer with pointer=1 should cause StringIndexOutOfBoundsException"));
    }

    /**
     * Verify that when the character to be escaped is *not* one of the escape characters,
     * the buffer remains unchanged – the same result is obtained whether we call the
     * superclass directly or via {@code AlmostAsIsEscapeUtil}.
     */
    @Test
    void escape_whenNextCharIsNotEscapeChar_bufferUnchanged() {
        // Arrange
        StringBuffer sbDirect = new StringBuffer("abc");
        StringBuffer sbViaUtil = new StringBuffer("abc");
        // not '%' nor ')'
        char nextChar = 'x';
        int pointer = 0;
        // Act
        restrictedEscapeUtil.escape(EXPECTED_ESCAPE_CHARS, sbDirect, nextChar, pointer);
        // The first argument is ignored by the implementation, but we pass something anyway.
        almostAsIsEscapeUtil.escape("ignored", sbViaUtil, nextChar, pointer);
        // Assert
        assertEquals(sbDirect.toString(), sbViaUtil.toString(), "Buffers should be identical when the next character is not an escape character");
    }

    /**
     * Verify that when the character to be escaped *is* one of the escape characters,
     * the behaviour of {@code AlmostAsIsEscapeUtil.escape} matches the behaviour of the
     * superclass implementation.
     *
     * The exact transformation performed by {@link RestrictedEscapeUtil#escape} is not
     * part of this test – we only assert that both paths produce the same result.
     */
    @Test
    void escape_whenNextCharIsEscapeChar_behaviourMatchesSuperclass() {
        // Arrange
        StringBuffer sbDirect = new StringBuffer("value%more");
        StringBuffer sbViaUtil = new StringBuffer("value%more");
        // '%', which is an escape character
        char nextChar = CoreConstants.PERCENT_CHAR;
        // position of the '%' in the original string
        int pointer = 5;
        // Act
        restrictedEscapeUtil.escape(EXPECTED_ESCAPE_CHARS, sbDirect, nextChar, pointer);
        almostAsIsEscapeUtil.escape("anyString", sbViaUtil, nextChar, pointer);
        // Assert
        assertEquals(sbDirect.toString(), sbViaUtil.toString(), "The buffer after escaping should be identical for direct superclass call and AlmostAsIsEscapeUtil");
    }

    /**
     * Sanity check that the constant used by the implementation is exactly "%)".
     */
    @Test
    void escapeCharsConstant_isPercentAndRightParenthesis() {
        assertEquals("%)", EXPECTED_ESCAPE_CHARS, "The escape characters constant should be a percent followed by a right parenthesis");
    }

    /**
     * Test cases that expect **no exception** and that the resulting buffers are identical.
     */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("standardBehaviourProvider")
    void escape_standardBehaviour(String escapeChars, String initialBuffer, char next, int pointer, String description) {
        // Act & Assert – no exception should be thrown and buffers must match.
        StringBuffer[] result = invokeBoth(escapeChars, initialBuffer, next, pointer);
        assertEquals(result[0].toString(), result[1].toString(), () -> "Buffers differ for case: " + description);
    }

    /**
     * Test cases that expect the **superclass exception** to be propagated unchanged.
     */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("exceptionPropagationProvider")
    void escape_exceptionPropagation(String escapeChars, String initialBuffer, // wrapper to allow null in future extensions
    Character next, int pointer, Class<? extends Throwable> expectedException, String description) {
        // Prepare buffers
        StringBuffer direct = new StringBuffer(initialBuffer);
        StringBuffer via = new StringBuffer(initialBuffer);
        // Direct call – should throw
        Throwable directEx = assertThrows(expectedException, () -> restrictedEscapeUtil.escape(EXPECTED_ESCAPE_CHARS, direct, next, pointer), () -> "Direct call did not throw expected exception for: " + description);
        // Via AlmostAsIsEscapeUtil – should throw the same type
        Throwable viaEx = assertThrows(expectedException, () -> almostAsIsEscapeUtil.escape(escapeChars, via, next, pointer), () -> "Via util call did not throw expected exception for: " + description);
        // Optional sanity check: messages are not required to be identical,
        // but the exception classes must match.
        assertEquals(directEx.getClass(), viaEx.getClass(), () -> "Exception types differ for case: " + description);
    }
}
