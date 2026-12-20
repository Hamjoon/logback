package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

/**
 * Tests for {@link TimeBasedRollingPolicy#start()}.
 *
 * This test verifies that the policy fails fast when the mandatory
 * {@code fileNamePattern} property has not been configured. According to the
 * implementation, an {@link IllegalStateException} should be thrown with a
 * clear message.
 */
public class TimeBasedRollingPolicy_start_1_SBTest {

    @Test(expected = IllegalStateException.class)
    public void testStartWithoutFileNamePatternThrows() {
        // Create a policy instance with a fresh context.
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(new ContextBase());

        // Do NOT set the required fileNamePattern property.
        // The call to start() must throw IllegalStateException.
        policy.start();
    }
}
