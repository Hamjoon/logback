package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_getCheckIncrement_5_STest {

    @Test
    public void testGetCheckIncrement() {
        // Create a new policy instance
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();

        // Verify the default check increment is Duration.ZERO
        assertEquals("Default check increment should be ZERO", Duration.ZERO, policy.getCheckIncrement());

        // Define a non‑zero duration and set it on the policy
        Duration customIncrement = Duration.buildDuration("5 minutes");
        policy.setCheckIncrement(customIncrement);

        // Verify that getCheckIncrement returns the value we set
        assertEquals("Check increment should reflect the value set via setCheckIncrement",
                     customIncrement, policy.getCheckIncrement());
    }
}
