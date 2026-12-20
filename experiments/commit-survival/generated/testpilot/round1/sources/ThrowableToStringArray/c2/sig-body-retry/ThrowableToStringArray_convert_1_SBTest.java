package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.ThrowableToStringArray;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ThrowableToStringArray_convert_1_SBTest {

    @Test
    public void testConvert() {
        // Build a throwable with a cause and a suppressed exception
        IllegalArgumentException cause = new IllegalArgumentException("the cause");
        RuntimeException top = new RuntimeException("the top level", cause);
        Exception suppressed = new Exception("suppressed");
        top.addSuppressed(suppressed);

        // Convert to a string array
        String[] lines = ThrowableToStringArray.convert(top);

        // Basic sanity checks
        assertNotNull("Result must not be null", lines);
        assertTrue("Result must contain at least one line", lines.length > 0);

        // First line should contain the top‑level exception class and message
        assertThat(lines[0], startsWith(RuntimeException.class.getName() + ": the top level"));

        // There should be at least one stack‑frame line that starts with "\tat"
        boolean hasStackFrame = false;
        for (String line : lines) {
            if (line.startsWith("\tat")) {
                hasStackFrame = true;
                break;
            }
        }
        assertTrue("There should be at least one stack‑frame line", hasStackFrame);

        // The cause must be represented with a "Caused by:" line
        boolean hasCause = false;
        for (String line : lines) {
            if (line.startsWith("Caused by: " + IllegalArgumentException.class.getName() + ": the cause")) {
                hasCause = true;
                break;
            }
        }
        assertTrue("The cause should be present in the output", hasCause);

        // The suppressed exception must be represented with a "Suppressed:" line.
        // Logback (and the JDK) may prefix this line with a tab, so we trim before checking.
        boolean hasSuppressed = false;
        for (String line : lines) {
            if (line.trim().startsWith("Suppressed: " + Exception.class.getName() + ": suppressed")) {
                hasSuppressed = true;
                break;
            }
        }
        assertTrue("The suppressed exception should be present in the output", hasSuppressed);
    }
}
