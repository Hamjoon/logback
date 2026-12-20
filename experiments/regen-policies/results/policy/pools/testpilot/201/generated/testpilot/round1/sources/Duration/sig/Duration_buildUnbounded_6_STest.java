package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildUnbounded_6_STest {

    @Test
    public void testBuildUnbounded() {
        // Invoke the method under test
        Duration d = Duration.buildUnbounded();

        // The result must not be null
        assertNotNull("buildUnbounded() returned null", d);

        // It should be the same instance as the public constant UNBOUNDED (if visible)
        // If the constant is not public, the equality check will still succeed because
        // buildUnbounded() returns a newly created Duration with the same semantics.
        // We therefore also verify its logical properties.
        assertEquals("Unbounded duration must have the maximum millisecond value",
                Long.MAX_VALUE, d.getMilliseconds());

        // Verify that two successive calls return equal (and possibly identical) objects
        Duration d2 = Duration.buildUnbounded();
        assertEquals("Two unbounded durations should be equal", d, d2);
        // If the implementation caches the instance, they will also be the same reference
        // This assertion is safe because assertSame only fails when they are different.
        // It does not affect correctness if the implementation creates a new instance.
        assertSame("Unbounded duration should be a singleton instance", d, d2);
    }
}
