package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.ThrowableToStringArray;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;

public class ThrowableToStringArray_convert_1_SBTest {

    @Test
    public void testConvert() {
        // Build a throwable hierarchy with a cause and a suppressed exception
        IllegalArgumentException cause = new IllegalArgumentException("cause message");
        Exception root = new Exception("root message", cause);
        Exception suppressed = new Exception("suppressed message");
        root.addSuppressed(suppressed);

        // Convert the throwable to a string array
        String[] lines = ThrowableToStringArray.convert(root);

        // Basic sanity checks
        assertNotNull("Result must not be null", lines);
        assertTrue("Result must contain at least one line", lines.length > 0);

        // The first line should be the root exception description
        assertEquals("java.lang.Exception: root message", lines[0]);

        // Verify that the cause is represented correctly
        boolean hasCauseLine = Arrays.stream(lines)
                .anyMatch(l -> l.startsWith("Caused by: java.lang.IllegalArgumentException: cause message"));
        assertTrue("Converted output must contain the cause line", hasCauseLine);

        // Verify that the suppressed exception is represented correctly
        boolean hasSuppressedLine = Arrays.stream(lines)
                .anyMatch(l -> l.startsWith("Suppressed: java.lang.Exception: suppressed message"));
        assertTrue("Converted output must contain the suppressed exception line", hasSuppressedLine);

        // Optional: ensure that stack‑trace elements are present (they start with a tab character)
        long stackTraceLines = Arrays.stream(lines)
                .filter(l -> l.startsWith("\tat "))
                .count();
        assertTrue("There should be at least one stack‑trace element", stackTraceLines > 0);
    }
}
