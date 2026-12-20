package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.ThrowableToStringArray;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThrowableToStringArray_convert_1_SBTest {

    @Test
    public void testConvert() {
        // Build a throwable hierarchy with a cause and a suppressed exception
        IllegalArgumentException cause = new IllegalArgumentException("cause message");
        RuntimeException main = new RuntimeException("main message", cause);
        NullPointerException suppressed = new NullPointerException("suppressed");
        main.addSuppressed(suppressed);

        // Convert the throwable to a string array
        String[] lines = ThrowableToStringArray.convert(main);

        // Basic sanity checks
        assertNotNull("Result must not be null", lines);
        assertTrue("Result must contain at least one line", lines.length > 0);

        // The first line should contain the main exception class and its message
        String expectedFirst = RuntimeException.class.getName() + ": main message";
        assertEquals("First line should describe the main exception", expectedFirst, lines[0]);

        // Verify that a line for the suppressed exception is present
        boolean foundSuppressed = false;
        for (String line : lines) {
            // Logback may or may not prefix the line with a tab; we accept both forms.
            if (line.contains("Suppressed: " + NullPointerException.class.getName())) {
                foundSuppressed = true;
                assertTrue("Suppressed line must contain the suppressed message",
                        line.contains("suppressed"));
                break;
            }
        }
        assertTrue("Suppressed exception line not found", foundSuppressed);

        // Verify that a line for the cause is present
        boolean foundCause = false;
        for (String line : lines) {
            if (line.startsWith("Caused by: " + IllegalArgumentException.class.getName())) {
                foundCause = true;
                assertTrue("Cause line must contain the cause message",
                        line.contains("cause message"));
                break;
            }
        }
        assertTrue("Cause exception line not found", foundCause);
    }
}
