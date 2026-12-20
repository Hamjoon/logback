package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimeBasedRollingPolicy_isTriggeringEvent_9_STest {

    @Test
    public void testIsTriggeringEvent() throws Exception {
        // ------------------------------------------------------------
        // Set up a minimal TimeBasedRollingPolicy instance
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(context);
        // a simple daily pattern – the actual pattern does not matter for the test
        policy.setFileNamePattern(new FileNamePattern("test-%d{yyyy-MM-dd}.log", context));
        policy.start();

        // ------------------------------------------------------------
        // Create a temporary active log file (the content is irrelevant)
        // ------------------------------------------------------------
        File activeFile = File.createTempFile("logback-test", ".log");
        activeFile.deleteOnExit();

        // ------------------------------------------------------------
        // Access the private 'nextCheck' field via reflection
        // ------------------------------------------------------------
        Field nextCheckField = TimeBasedRollingPolicy.class.getDeclaredField("nextCheck");
        nextCheckField.setAccessible(true);

        // ------------------------------------------------------------
        // 1) Simulate a past nextCheck → should trigger a rollover
        // ------------------------------------------------------------
        long past = System.currentTimeMillis() - 1_000L; // 1 second in the past
        nextCheckField.setLong(policy, past);
        boolean triggeredPast = policy.isTriggeringEvent(activeFile, null);
        assertTrue("Policy should trigger when nextCheck is in the past", triggeredPast);

        // ------------------------------------------------------------
        // 2) Simulate a future nextCheck → should NOT trigger a rollover
        // ------------------------------------------------------------
        long future = System.currentTimeMillis() + 100_000L; // far in the future
        nextCheckField.setLong(policy, future);
        boolean triggeredFuture = policy.isTriggeringEvent(activeFile, null);
        assertFalse("Policy should not trigger when nextCheck is in the future", triggeredFuture);

        // Clean up
        policy.stop();
    }
}
