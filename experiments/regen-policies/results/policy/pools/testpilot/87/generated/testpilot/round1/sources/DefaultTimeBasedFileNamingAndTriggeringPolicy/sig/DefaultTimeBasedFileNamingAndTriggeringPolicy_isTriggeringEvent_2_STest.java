package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;

/**
 * Tests for {@link DefaultTimeBasedFileNamingAndTriggeringPolicy#isTriggeringEvent(File, Object)}.
 * The test manipulates the internal {@code nextCheck} field via reflection to
 * simulate the passage of time without needing a full RollingPolicy configuration.
 */
public class DefaultTimeBasedFileNamingAndTriggeringPolicy_isTriggeringEvent_2_STest {

    @Test
    public void testIsTriggeringEvent() throws IOException, NoSuchFieldException, IllegalAccessException {
        // Create a temporary file that will act as the active log file.
        File activeFile = File.createTempFile("logback-test-", ".log");
        // Ensure the file is deleted on JVM exit.
        activeFile.deleteOnExit();

        // Set the file's last modified time to "now".
        long now = System.currentTimeMillis();
        assertTrue(activeFile.setLastModified(now));

        // Instantiate the policy (generic type is Object because we never use the event).
        DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy = new DefaultTimeBasedFileNamingAndTriggeringPolicy<>();

        // --------------------------------------------------------------------
        // Scenario 1: nextCheck is in the future → the file is considered old → trigger.
        // --------------------------------------------------------------------
        long futureNextCheck = now + 10_000L; // 10 seconds in the future
        setNextCheck(policy, futureNextCheck);
        assertTrue("Policy should trigger when nextCheck is in the future", policy.isTriggeringEvent(activeFile, null));

        // --------------------------------------------------------------------
        // Scenario 2: nextCheck is in the past (or now) → the file is up‑to‑date → no trigger.
        // --------------------------------------------------------------------
        long pastNextCheck = now - 1_000L; // 1 second in the past
        setNextCheck(policy, pastNextCheck);
        assertFalse("Policy should not trigger when nextCheck is in the past", policy.isTriggeringEvent(activeFile, null));
    }

    /**
     * Utility method that uses reflection to set the private {@code nextCheck} field
     * of {@link DefaultTimeBasedFileNamingAndTriggeringPolicy}.
     *
     * @param policy the policy instance
     * @param value  the value to set for {@code nextCheck}
     */
    private static void setNextCheck(DefaultTimeBasedFileNamingAndTriggeringPolicy<?> policy, long value)
            throws NoSuchFieldException, IllegalAccessException {
        Field nextCheckField = DefaultTimeBasedFileNamingAndTriggeringPolicy.class.getDeclaredField("nextCheck");
        nextCheckField.setAccessible(true);
        nextCheckField.setLong(policy, value);
    }
}
