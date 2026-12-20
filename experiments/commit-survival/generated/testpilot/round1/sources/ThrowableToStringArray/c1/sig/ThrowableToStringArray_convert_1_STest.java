package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.ThrowableToStringArray;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ThrowableToStringArray_convert_1_STest {

    @Test
    public void testConvert() {
        // ----- non‑null throwable -------------------------------------------------
        IllegalArgumentException ex = new IllegalArgumentException("bad");
        String[] lines = ThrowableToStringArray.convert(ex);

        // basic sanity checks
        assertNotNull("Result must not be null", lines);
        assertTrue("Result must contain at least one line", lines.length > 0);

        // first line should contain the exception class and message
        assertThat("First line should start with the exception description",
                lines[0], Matchers.startsWith("java.lang.IllegalArgumentException: bad"));

        // the stack trace should contain the name of this test class somewhere
        boolean containsTestClass = false;
        for (String line : lines) {
            if (line != null && line.contains(this.getClass().getName())) {
                containsTestClass = true;
                break;
            }
        }
        assertTrue("Stack trace should contain the test class name", containsTestClass);

        // ----- null throwable -----------------------------------------------------
        String[] nullResult = ThrowableToStringArray.convert(null);
        assertNotNull("Result for null must not be null", nullResult);
        assertArrayEquals("Result for null must be the empty constant array",
                CoreConstants.EMPTY_STRING_ARRAY, nullResult);
    }
}
