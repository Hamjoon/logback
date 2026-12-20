package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.TimeUnit;

/**
 * Tests for {@link SizeBasedTriggeringPolicy#getCheckIncrement()}.
 */
public class SizeBasedTriggeringPolicy_getCheckIncrement_5_SBTest {

    @Test
    public void testGetCheckIncrement() {
        // Create a policy instance
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();

        // Verify the default check increment (should be a non‑null Duration with length 0)
        Duration defaultInc = policy.getCheckIncrement();
        assertNotNull("Default check increment must not be null", defaultInc);
        assertEquals("Default check increment length should be 0", 0L, defaultInc.getLength());

        // Create a custom Duration and set it on the policy
        Duration customInc = new Duration();
        customInc.setLength(5);
        customInc.setUnit(TimeUnit.SECONDS);
        policy.setCheckIncrement(customInc);

        // The getter should now return the same instance that was set
        assertSame("Getter should return the Duration that was set", customInc, policy.getCheckIncrement());
    }
}
