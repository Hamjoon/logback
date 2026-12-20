package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_getCheckIncrement_5_SBTest {

    @Test
    public void testGetCheckIncrement() {
        // Create a SizeBasedTriggeringPolicy instance (type parameter can be any Object)
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();

        // Verify the default checkIncrement is a zero‑length Duration
        Duration defaultIncrement = new Duration(0L);
        assertEquals("Default checkIncrement should be a zero‑length Duration",
                defaultIncrement, policy.getCheckIncrement());

        // Define a non‑zero Duration (10 minutes) and set it on the policy
        long tenMinutesInMs = 10L * 60L * 1000L;
        Duration customIncrement = new Duration(tenMinutesInMs);
        policy.setCheckIncrement(customIncrement);

        // Verify that getCheckIncrement returns the value that was set
        assertEquals("getCheckIncrement should return the value set via setCheckIncrement",
                customIncrement, policy.getCheckIncrement());
    }
}
