package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.SizeBasedTriggeringPolicy;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_getCheckIncrement_5_SBTest {

    @Test
    public void testGetCheckIncrement() {
        // Create a policy and set a custom check increment
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        Duration customInc = Duration.buildDuration("5 minutes");
        policy.setCheckIncrement(customInc);

        // Verify that the getter returns the same instance that was set
        assertSame("Getter should return the exact Duration instance set via setter",
                customInc, policy.getCheckIncrement());

        // Verify default behavior when no explicit value is set
        SizeBasedTriggeringPolicy<Object> defaultPolicy = new SizeBasedTriggeringPolicy<>();
        Duration defaultInc = defaultPolicy.getCheckIncrement();
        assertNotNull("Default check increment should never be null", defaultInc);
    }
}
