package ch.qos.logback.core.helpers;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThrowableToStringArray_convert_1_STest {

    @Test
    public void testConvert() {
        // Prepare an exception with a cause to exercise the full stack‑trace conversion
        IllegalArgumentException cause = new IllegalArgumentException("bad");
        RuntimeException ex = new RuntimeException("wrapper", cause);

        // Build the expected String[] by using the same algorithm that the implementation uses:
        // print the stack trace to a StringWriter and split on CoreConstants.LINE_SEPARATOR
        java.io.StringWriter sw = new java.io.StringWriter();
        java.io.PrintWriter pw = new java.io.PrintWriter(sw);
        ex.printStackTrace(pw);
        pw.flush();
        String[] expected = sw.toString().split(CoreConstants.LINE_SEPARATOR);

        // Call the method under test
        String[] actual = ThrowableToStringArray.convert(ex);

        // Verify that the conversion matches the expected representation
        assertArrayEquals("Converted stack trace should match the printed stack trace", expected, actual);

        // Also verify the null‑argument contract (should return an empty array)
        String[] nullResult = ThrowableToStringArray.convert(null);
        assertEquals("Null throwable should yield an empty array", 0, nullResult.length);
    }
}
