package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildUnbounded_6_STest {

    @Test
    public void testBuildUnbounded() {
        // Act: build an unbounded Duration
        Duration unbounded = Duration.buildUnbounded();

        // Assert: the result should not be null
        assertNotNull("Duration.buildUnbounded() returned null", unbounded);

        // Assert: it should be the same instance as the public UNBOUNDED constant (if available)
        // If the constant is not public, fall back to checking its internal state.
        try {
            // Prefer a reference equality check against the public constant
            assertSame("Duration.buildUnbounded() should return the shared UNBOUNDED instance",
                    Duration.UNBOUNDED, unbounded);
        } catch (NoSuchFieldError | IllegalAccessError e) {
            // If the constant is not accessible, verify that the duration represents an effectively infinite value.
            // In Logback, an unbounded duration is represented by Long.MAX_VALUE milliseconds.
            assertEquals("Unbounded duration should have the maximum long value in milliseconds",
                    Long.MAX_VALUE, unbounded.getMilliseconds());
        }
    }
}
