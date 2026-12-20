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

        // Call the method under test
        String[] actual = ThrowableToStringArray.convert(ex);

        // -----------------------------------------------------------------
        // Basic sanity checks – the array must not be empty and must start
        // with the top‑level exception description.
        // -----------------------------------------------------------------
        assertNotNull("Result must not be null", actual);
        assertTrue("Result must contain at least one line", actual.length > 0);
        assertEquals("First line must contain the top‑level exception",
                "java.lang.RuntimeException: wrapper", actual[0]);

        // -----------------------------------------------------------------
        // The conversion performed by Logback collapses duplicate stack frames
        // and inserts a marker line "[common frames omitted]".  Verify that this
        // marker is present somewhere in the output.
        // -----------------------------------------------------------------
        boolean omittedMarkerFound = false;
        for (String line : actual) {
            if (line.contains("[common frames omitted]")) {
                omittedMarkerFound = true;
                break;
            }
        }
        assertTrue("Converted stack trace should contain the '[common frames omitted]' marker",
                omittedMarkerFound);

        // -----------------------------------------------------------------
        // Verify that the cause is rendered correctly (the "Caused by" line).
        // -----------------------------------------------------------------
        boolean causedByFound = false;
        for (String line : actual) {
            if (line.startsWith("Caused by: java.lang.IllegalArgumentException: bad")) {
                causedByFound = true;
                break;
            }
        }
        assertTrue("Converted stack trace should contain the cause description",
                causedByFound);

        // -----------------------------------------------------------------
        // Also verify the null‑argument contract (should return an empty array)
        // -----------------------------------------------------------------
        String[] nullResult = ThrowableToStringArray.convert(null);
        assertNotNull("Result for null argument must not be null", nullResult);
        assertEquals("Null throwable should yield an empty array", 0, nullResult.length);
    }
}
