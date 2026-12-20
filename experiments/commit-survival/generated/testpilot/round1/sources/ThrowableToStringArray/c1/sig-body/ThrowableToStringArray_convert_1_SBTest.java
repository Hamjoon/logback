package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.ThrowableToStringArray;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ThrowableToStringArray_convert_1_SBTest {

    @Test
    public void testConvert() {
        // Arrange: create a throwable with a cause to exercise the full conversion logic
        IllegalArgumentException cause = new IllegalArgumentException("cause message");
        RuntimeException top = new RuntimeException("top message", cause);

        // Act: convert the throwable to a string array
        String[] result = ThrowableToStringArray.convert(top);

        // Assert: basic sanity checks
        assertNotNull("Result must not be null", result);
        assertTrue("Result must contain at least one element", result.length > 0);

        // The first line should contain the top‑level exception class and message
        assertThat("First line should describe the top exception",
                result[0], Matchers.containsString("java.lang.RuntimeException: top message"));

        // The array should contain a "Caused by" line for the nested exception
        boolean hasCauseLine = false;
        // The array should contain at least one stack‑trace element (lines starting with "\tat ")
        boolean hasStackLine = false;

        for (String line : result) {
            if (line.startsWith("Caused by: java.lang.IllegalArgumentException: cause message")) {
                hasCauseLine = true;
            }
            if (line.startsWith("\tat ")) {
                hasStackLine = true;
            }
        }

        assertTrue("Result should contain a 'Caused by' line for the nested exception", hasCauseLine);
        assertTrue("Result should contain at least one stack‑trace line", hasStackLine);
    }
}
