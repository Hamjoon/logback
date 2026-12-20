package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;

/**
 * Tests the {@link TimeBasedRollingPolicy#isTriggeringEvent(File, Object)} method.
 * The test manipulates the private {@code nextCheck} field via reflection to
 * simulate both a past and a future roll‑over time.
 */
public class TimeBasedRollingPolicy_isTriggeringEvent_9_STest {

    @Test
    public void testIsTriggeringEvent() throws Exception {
        // Create a temporary file to act as the active log file.
        File activeFile = File.createTempFile("logback-test", ".log");
        activeFile.deleteOnExit();

        // Instantiate the policy (raw type is sufficient for the test).
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();

        // -----------------------------------------------------------------
        // 1) Simulate a situation where the next scheduled roll‑over time
        //    is already in the past – the method should return true.
        // -----------------------------------------------------------------
        setNextCheck(policy, System.currentTimeMillis() - 1_000L); // 1 second ago
        boolean shouldTrigger = policy.isTriggeringEvent(activeFile, null);
        assertTrue("Policy should trigger when nextCheck is in the past", shouldTrigger);

        // -----------------------------------------------------------------
        // 2) Simulate a situation where the next scheduled roll‑over time
        //    is still in the future – the method should return false.
        // -----------------------------------------------------------------
        setNextCheck(policy, System.currentTimeMillis() + 60_000L); // 1 minute ahead
        boolean shouldNotTrigger = policy.isTriggeringEvent(activeFile, null);
        assertFalse("Policy should not trigger when nextCheck is in the future", shouldNotTrigger);
    }

    /**
     * Utility method that uses reflection to set the private {@code nextCheck}
     * field of {@link TimeBasedRollingPolicy}. This field holds the timestamp
     * (in milliseconds) of the next scheduled time‑based roll‑over.
     *
     * @param policy the policy instance whose field is to be modified
     * @param value  the timestamp to set
     * @throws Exception if reflection fails
     */
    private static void setNextCheck(TimeBasedRollingPolicy<?> policy, long value) throws Exception {
        Field nextCheckField = TimeBasedRollingPolicy.class.getDeclaredField("nextCheck");
        nextCheckField.setAccessible(true);
        nextCheckField.setLong(policy, value);
    }
}
