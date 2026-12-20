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

        // Verify the default check increment (should be a zero duration)
        Duration defaultInc = policy.getCheckIncrement();
        assertNotNull("Default check increment must not be null", defaultInc);
        // The Duration class in Logback exposes its value via getMilliseconds()
        long defaultMillis = defaultInc.getMilliseconds();
        assertEquals("Default check increment should be zero milliseconds", 0L, defaultMillis);

        // Create a custom Duration and set it on the policy
        Duration customInc = new Duration(5L, TimeUnit.SECONDS);
        policy.setCheckIncrement(customInc);

        // The getter should now return the same instance that was set
        assertSame("Getter should return the Duration that was set", customInc, policy.getCheckIncrement());
    }
}
