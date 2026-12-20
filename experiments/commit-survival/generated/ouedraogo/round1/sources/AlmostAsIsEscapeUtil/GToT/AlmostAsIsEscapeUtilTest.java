package ch.qos.logback.core.pattern.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link AlmostAsIsEscapeUtil}.
 *
 * The class under test overrides {@code escape(String, StringBuffer, char, int)} and
 * delegates to {@link RestrictedEscapeUtil#escape(String, StringBuffer, char, int)} with a
 * fixed set of characters – the percent sign and the right parenthesis – regardless of the
 * {@code escapeChars} argument supplied by the caller.
 *
 * The tests therefore concentrate on three aspects:
 *
 * 1. **Basic functional behaviour** – that the characters ‘%’ and ‘)’ are escaped
 *    (the default behaviour of {@code RestrictedEscapeUtil} is to prepend a back‑slash
 *    before any character that appears in the supplied {@code escapeChars} string).
 *
 * 2. **Edge‑case handling** – passing {@code null} for the optional {@code escapeChars}
 *    argument, an empty {@link StringBuffer}, a character that is *not* in the escape set,
 *    and unusual pointer values.
 *
 * 3. **Robustness** – ensuring that a {@code null} {@link StringBuffer} results in the
 *    expected {@link NullPointerException}.
 *
 * The implementation of {@link RestrictedEscapeUtil} is not part of the test scope,
 * but its contract (escape by prefixing ‘\\’) is documented in Logback source and is
 * relied upon here.
 */
public class AlmostAsIsEscapeUtilTest {

    /**
     * Helper that creates a fresh instance of the class under test.
     */
    private AlmostAsIsEscapeUtil createUtil() {
        return new AlmostAsIsEscapeUtil();
    }

    /**
     * Verify that a percent sign is escaped (a back‑slash is inserted before it).
     */
    @Test
    public void testEscapeEscapesPercentCharacter() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer("file");
        // The escapeChars argument is ignored by the implementation – we pass a dummy value.
        util.escape("dummy", buf, CoreConstants.PERCENT_CHAR, 0);
        // Expected result: "file\%"
        assertEquals("file\\%", buf.toString());
    }

    /**
     * Verify that a right parenthesis is escaped.
     */
    @Test
    public void testEscapeEscapesRightParenthesis() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer("log");
        util.escape(null, buf, CoreConstants.RIGHT_PARENTHESIS_CHAR, 5);
        // Expected result: "log\)"
        assertEquals("log\\)", buf.toString());
    }

    /**
     * Characters that are *not* in the escape set must be left untouched.
     */
    @Test
    public void testEscapeLeavesOtherCharactersUnchanged() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer("abc");
        util.escape("any", buf, 'x', 1);
        // No escaping should happen – buffer stays the same.
        assertEquals("abc", buf.toString());
    }

    /**
     * The method must work correctly when the buffer is initially empty.
     */
    @Test
    public void testEscapeWithEmptyBuffer() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer();
        util.escape("ignored", buf, CoreConstants.PERCENT_CHAR, 0);
        // Expected: just the escaped percent sign.
        assertEquals("\\%", buf.toString());
    }

    /**
     * Supplying {@code null} for the {@code escapeChars} argument must not cause a
     * {@link NullPointerException} because the implementation does not use it.
     */
    @Test
    public void testEscapeIgnoresNullEscapeCharsArgument() {
        AlmostAsIsEscapeUtil util = createUtil();
        StringBuffer buf = new StringBuffer("test");
        // No exception should be thrown.
        util.escape(null, buf, CoreConstants.PERCENT_CHAR, -1);
        assertEquals("test\\%", buf.toString());
    }

    /**
     * The {@code pointer} argument is not used by the current implementation.
     * Supplying extreme values (negative, zero, large) should have no effect
     * on the escaping logic.
     */
    @Test
    public void testEscapeWithVariousPointerValues() {
        AlmostAsIsEscapeUtil util = createUtil();

        StringBuffer buf1 = new StringBuffer("a");
        util.escape("", buf1, CoreConstants.PERCENT_CHAR, -100);
        assertEquals("a\\%", buf1.toString());

        StringBuffer buf2 = new StringBuffer("b");
        util.escape("", buf2, CoreConstants.RIGHT_PARENTHESIS_CHAR, 0);
        assertEquals("b\\)", buf2.toString());

        StringBuffer buf3 = new StringBuffer("c");
        util.escape("", buf3, CoreConstants.RIGHT_PARENTHESIS_CHAR, Integer.MAX_VALUE);
        assertEquals("c\\)", buf3.toString());
    }

    /**
     * Passing a {@code null} {@link StringBuffer} must result in a
     * {@link NullPointerException} because the underlying implementation attempts
     * to operate on the buffer.
     */
    @Test(expected = NullPointerException.class)
    public void testEscapeWithNullBufferThrowsException() {
        AlmostAsIsEscapeUtil util = createUtil();
        util.escape("", null, CoreConstants.PERCENT_CHAR, 0);
    }
}
