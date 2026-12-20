package ch.qos.logback.core.util;

import ch.qos.logback.core.util.SimpleInvocationGate;
import java.time.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SimpleInvocationGate_isTooSoon_1_STest {

    @Test
    public void testIsTooSoon() {
        // interval of 100 milliseconds
        SimpleInvocationGate gate = new SimpleInvocationGate(Duration.ofMillis(100L));

        // First invocation at time 100 should be allowed (not too soon)
        assertFalse("First call should not be too soon", gate.isTooSoon(100L));

        // Second invocation 50ms later (150 - 100) is within the interval → too soon
        assertTrue("Second call within interval should be too soon", gate.isTooSoon(150L));

        // Third invocation 150ms after the first (250 - 100) exceeds the interval → not too soon
        assertFalse("Third call after interval should not be too soon", gate.isTooSoon(250L));
    }
}
