package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.SizeBasedTriggeringPolicy;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_getCheckIncrement_5_STest {

    @Test
    public void testGetCheckIncrement() {
        // Create a policy instance (generic type can be Object)
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();

        // 1. Verify the default check increment is Duration.ZERO
        Duration defaultIncrement = policy.getCheckIncrement();
        assertEquals("Default check increment should be Duration.ZERO", Duration.ZERO, defaultIncrement);

        // 2. Set a custom check increment and verify the getter returns the same instance
        Duration customIncrement = Duration.buildDuration("10 seconds");
        policy.setCheckIncrement(customIncrement);
        Duration retrievedIncrement = policy.getCheckIncrement();
        assertEquals("Check increment should reflect the value set via setCheckIncrement()", 
                     customIncrement, retrievedIncrement);
    }
}
