package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_setCheckIncrement_6_STest {

    @Test
    public void testSetCheckIncrement() throws IOException, InterruptedException {
        // Create a temporary file larger than the max size we will set (5 bytes)
        File tempFile = File.createTempFile("logback-test", ".log");
        tempFile.deleteOnExit();
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            // write 10 bytes
            out.write(new byte[10]);
        }

        // Configure the policy
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        policy.setMaxFileSize(FileSize.valueOf("5B"));               // 5 bytes max
        policy.setCheckIncrement(Duration.buildDuration("1 second")); // 1‑second increment
        policy.start();

        // First check – file size exceeds max, should trigger
        boolean firstTrigger = policy.isTriggeringEvent(tempFile, null);
        assertTrue("First call should trigger rollover", firstTrigger);

        // Second check immediately – should NOT trigger because of the check increment
        boolean secondTrigger = policy.isTriggeringEvent(tempFile, null);
        assertFalse("Second call within check increment should not trigger", secondTrigger);

        // Wait longer than the check increment
        Thread.sleep(1100L);

        // Third check – should trigger again
        boolean thirdTrigger = policy.isTriggeringEvent(tempFile, null);
        assertTrue("Third call after check increment should trigger again", thirdTrigger);

        // Clean up
        policy.stop();
    }
}
