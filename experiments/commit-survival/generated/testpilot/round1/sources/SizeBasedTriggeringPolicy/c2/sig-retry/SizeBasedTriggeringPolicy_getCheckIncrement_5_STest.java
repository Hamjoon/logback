package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.SizeBasedTriggeringPolicy;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.TimeUnit;

public class SizeBasedTriggeringPolicy_getCheckIncrement_5_STest {

    @Test
    public void testGetCheckIncrement() {
        // Create a policy instance (generic type can be Object)
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();

        // 1. Verify the default check increment is a zero duration
        Duration defaultIncrement = policy.getCheckIncrement();
        assertNotNull("Default check increment should not be null", defaultIncrement);
        assertEquals("Default check increment should have a duration of 0",
                     0L, defaultIncrement.getDuration());

        // 2. Set a custom check increment and verify the getter returns the same instance
        Duration customIncrement = new Duration(10, TimeUnit.SECONDS);
        policy.setCheckIncrement(customIncrement);
        Duration retrievedIncrement = policy.getCheckIncrement();

        // The policy should keep the exact instance we supplied
        assertSame("Check increment should be the same instance set via setCheckIncrement()",
                   customIncrement, retrievedIncrement);

        // And its values should match what we set
        assertEquals(10L, retrievedIncrement.getDuration());
        assertEquals(TimeUnit.SECONDS, retrievedIncrement.getUnit());
    }
}
