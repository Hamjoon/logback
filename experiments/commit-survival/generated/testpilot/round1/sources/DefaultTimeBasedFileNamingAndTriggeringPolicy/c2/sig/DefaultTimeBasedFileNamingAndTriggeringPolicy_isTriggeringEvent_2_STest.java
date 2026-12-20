package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.lang.reflect.Field;

/**
 * Tests for {@link DefaultTimeBasedFileNamingAndTriggeringPolicy#isTriggeringEvent(File, Object)}.
 * The test manipulates the internal {@code nextCheck} field to simulate
 * both a past and a future rollover time.
 */
public class DefaultTimeBasedFileNamingAndTriggeringPolicy_isTriggeringEvent_2_STest {

    @Test
    public void testIsTriggeringEvent() throws Exception {
        // Create a temporary file to act as the active log file.
        File activeFile = File.createTempFile("logback-test", ".log");
        activeFile.deleteOnExit();

        // Instantiate the policy and start it (required for internal state init).
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy =
                new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        policy.start();

        // The field "nextCheck" lives in the superclass TimeBasedFileNamingAndTriggeringPolicyBase.
        Field nextCheckField = DefaultTimeBasedFileNamingAndTriggeringPolicy.class
                .getSuperclass()
                .getDeclaredField("nextCheck");
        nextCheckField.setAccessible(true);

        // --------------------------------------------------------------------
        // 1) Simulate a past rollover time – isTriggeringEvent should return true.
        // --------------------------------------------------------------------
        long past = System.currentTimeMillis() - 10_000L; // 10 seconds ago
        nextCheckField.setLong(policy, past);

        boolean triggeredPast = policy.isTriggeringEvent(activeFile, null);
        assertTrue("Expected triggering when nextCheck is in the past", triggeredPast);

        // --------------------------------------------------------------------
        // 2) Simulate a future rollover time – isTriggeringEvent should return false.
        // --------------------------------------------------------------------
        long future = System.currentTimeMillis() + 10_000L; // 10 seconds ahead
        nextCheckField.setLong(policy, future);

        boolean triggeredFuture = policy.isTriggeringEvent(activeFile, null);
        assertFalse("Expected no triggering when nextCheck is in the future", triggeredFuture);
    }
}
