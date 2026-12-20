package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeBasedFileNamingAndTriggeringPolicyBase_isStarted_1_STest {

    @Test
    public void testIsStarted() {
        // Arrange: create a concrete subclass (TimeBasedRollingPolicy) and configure it minimally
        ContextBase context = new ContextBase();
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        policy.setContext(context);
        // a simple file name pattern that Logback can parse
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.log");

        // Before start the policy must report not started
        assertFalse("Policy should not be started before start()", policy.isStarted());

        // Act: start the policy
        policy.start();

        // Assert: after a successful start, isStarted() must return true
        assertTrue("Policy should be started after successful start()", policy.isStarted());

        // Act: stop the policy
        policy.stop();

        // Assert: after stop, isStarted() must return false again
        assertFalse("Policy should not be started after stop()", policy.isStarted());
    }
}
