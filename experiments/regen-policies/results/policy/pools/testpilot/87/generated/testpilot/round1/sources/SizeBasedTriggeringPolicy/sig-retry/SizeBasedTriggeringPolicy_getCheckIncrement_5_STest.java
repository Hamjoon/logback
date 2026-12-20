package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_getCheckIncrement_5_STest {

    @Test
    public void testGetCheckIncrement() {
        // Create a new policy instance
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();

        // Verify the default check increment is zero milliseconds
        Duration defaultIncrement = new Duration(0L);
        assertEquals("Default check increment should be zero", defaultIncrement, policy.getCheckIncrement());

        // Define a non‑zero duration (5 minutes) and set it on the policy
        long fiveMinutesInMs = 5L * 60L * 1000L; // 5 minutes in milliseconds
        Duration customIncrement = new Duration(fiveMinutesInMs);
        policy.setCheckIncrement(customIncrement);

        // Verify that getCheckIncrement returns the value we set
        assertEquals("Check increment should reflect the value set via setCheckIncrement",
                     customIncrement, policy.getCheckIncrement());
    }
}
