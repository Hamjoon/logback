package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildUnbounded_6_SBTest {

    @Test
    public void testBuildUnbounded() {
        // Exercise the static factory method
        Duration unbounded = Duration.buildUnbounded();

        // Verify that the returned instance is not null
        assertNotNull("buildUnbounded() should not return null", unbounded);

        // Verify that the internal duration value equals Long.MAX_VALUE
        // The Duration class exposes the value via getDuration()
        assertEquals("The duration should be Long.MAX_VALUE for an unbounded instance",
                Long.MAX_VALUE, unbounded.getDuration());

        // Verify that two successive calls produce distinct objects
        Duration another = Duration.buildUnbounded();
        assertNotSame("Each call should return a new Duration instance", unbounded, another);
        assertEquals("Both instances must represent the same unbounded value",
                Long.MAX_VALUE, another.getDuration());
    }
}
