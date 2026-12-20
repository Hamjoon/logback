package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.ThrowableToStringArray;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ThrowableToStringArray#convert(Throwable)}.
 */
public class ThrowableToStringArray_convert_1_STest {

    @Test
    public void testConvert() {
        // ------------------------------------------------------------
        // 1) Normal exception with a cause – verify that the stack trace
        //    is correctly split into an array of lines.
        // ------------------------------------------------------------
        NullPointerException cause = new NullPointerException("null cause");
        IllegalArgumentException ex = new IllegalArgumentException("bad argument", cause);

        String[] result = ThrowableToStringArray.convert(ex);

        // The result must contain at least the exception line, one stack line,
        // the "Caused by" line and at least one stack line for the cause.
        assertNotNull("Result must not be null", result);
        assertTrue("Result must contain several lines", result.length >= 4);

        // First line – exception class and message
        assertThat(result[0], Matchers.startsWith("java.lang.IllegalArgumentException: bad argument"));

        // There should be at least one stack frame line that starts with a tab + "at"
        boolean foundStackFrame = false;
        for (int i = 1; i < result.length; i++) {
            if (result[i].startsWith("\tat ")) {
                foundStackFrame = true;
                break;
            }
        }
        assertTrue("At least one stack frame line should be present", foundStackFrame);

        // Find the "Caused by" line and verify its content
        boolean foundCausedBy = false;
        for (String line : result) {
            if (line.startsWith("Caused by: java.lang.NullPointerException: null cause")) {
                foundCausedBy = true;
                break;
            }
        }
        assertTrue("The cause should be represented with a 'Caused by' line", foundCausedBy);

        // ------------------------------------------------------------
        // 2) Null input – should return an empty array (no NPE)
        // ------------------------------------------------------------
        String[] nullResult = ThrowableToStringArray.convert(null);
        assertNotNull("Result for null input must not be null", nullResult);
        assertEquals("Result for null input must be empty", 0, nullResult.length);
    }
}
