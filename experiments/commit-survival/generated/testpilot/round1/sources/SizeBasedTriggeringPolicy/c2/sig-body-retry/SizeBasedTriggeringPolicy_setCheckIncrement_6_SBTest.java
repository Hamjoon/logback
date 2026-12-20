package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_setCheckIncrement_6_SBTest {

    @Test
    public void testSetCheckIncrement() throws Exception {
        // create a fresh policy instance
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();

        // --------------------------------------------------------------------
        // Verify that the internal checkIncrement field is updated by the setter
        // --------------------------------------------------------------------
        Field checkIncField = SizeBasedTriggeringPolicy.class.getDeclaredField("checkIncrement");
        checkIncField.setAccessible(true);

        Duration defaultInc = (Duration) checkIncField.get(policy);
        assertNotNull("Default checkIncrement should not be null", defaultInc);

        // use the current Duration API (parse) instead of the removed buildDuration
        Duration newInc = Duration.parse("5 seconds");
        policy.setCheckIncrement(newInc);

        Duration afterInc = (Duration) checkIncField.get(policy);
        assertSame("checkIncrement should be replaced by the new Duration instance", newInc, afterInc);

        // --------------------------------------------------------------------
        // Verify that the new increment influences the triggering behaviour
        // --------------------------------------------------------------------
        // Force the next check to happen immediately
        Field nextCheckField = SizeBasedTriggeringPolicy.class.getDeclaredField("nextCheck");
        nextCheckField.setAccessible(true);
        nextCheckField.setLong(policy, 0L);

        // Set a tiny max file size so that our test file will exceed it
        policy.setMaxFileSize(new FileSize(1L));

        // Create a temporary file larger than the max size
        File tempFile = File.createTempFile("logback-test", ".log");
        tempFile.deleteOnExit();
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(new byte[10]); // 10 bytes > 1 byte max
        }

        // First call: should trigger because nextCheck == 0 and file size exceeds max
        boolean firstTrigger = policy.isTriggeringEvent(tempFile, null);
        assertTrue("First call should trigger the rollover", firstTrigger);

        // Second call: should NOT trigger because nextCheck has been advanced by the new increment (5 s)
        boolean secondTrigger = policy.isTriggeringEvent(tempFile, null);
        assertFalse("Second call should not trigger until the check interval elapses", secondTrigger);
    }
}
