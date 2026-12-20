package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_getCheckIncrement_5_SBTest {

    @Test
    public void testGetCheckIncrement() {
        // Create a SizeBasedTriggeringPolicy instance (type parameter can be any Object)
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();

        // Verify the default checkIncrement is Duration.ZERO
        assertEquals("Default checkIncrement should be Duration.ZERO",
                Duration.ZERO, policy.getCheckIncrement());

        // Define a non‑zero Duration and set it on the policy
        Duration customIncrement = Duration.buildDuration("10 minutes");
        policy.setCheckIncrement(customIncrement);

        // Verify that getCheckIncrement returns the value that was set
        assertSame("getCheckIncrement should return the exact instance set via setCheckIncrement",
                customIncrement, policy.getCheckIncrement());
    }
}
