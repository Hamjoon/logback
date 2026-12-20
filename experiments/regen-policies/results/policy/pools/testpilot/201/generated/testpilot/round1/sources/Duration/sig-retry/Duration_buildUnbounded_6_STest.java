package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildUnbounded_6_STest {

    @Test
    public void testBuildUnbounded() {
        // Invoke the method under test
        Duration d = Duration.buildUnbounded();

        // The result must not be null
        assertNotNull("buildUnbounded() returned null", d);

        // Verify the logical property of an unbounded duration
        assertEquals("Unbounded duration must have the maximum millisecond value",
                Long.MAX_VALUE, d.getMilliseconds());

        // Create a second instance and compare its logical state with the first one
        Duration d2 = Duration.buildUnbounded();

        // Both instances must represent the same logical duration
        assertEquals("Two unbounded durations should have the same milliseconds",
                d.getMilliseconds(), d2.getMilliseconds());

        // Their string representations (if any) should also match
        assertEquals("String representations of unbounded durations should match",
                d.toString(), d2.toString());

        // Do NOT assert reference equality or rely on equals() implementation,
        // because Duration may not override equals() and may return distinct objects.
    }
}
