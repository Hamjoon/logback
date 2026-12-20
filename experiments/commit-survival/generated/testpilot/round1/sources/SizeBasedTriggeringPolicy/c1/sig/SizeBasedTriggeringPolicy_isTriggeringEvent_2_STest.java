package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * Tests the {@link SizeBasedTriggeringPolicy#isTriggeringEvent(File, Object)} method.
 */
public class SizeBasedTriggeringPolicy_isTriggeringEvent_2_STest {

    @Test
    public void testIsTriggeringEvent() throws IOException {
        // Create a temporary file that will act as the active log file.
        File tempFile = File.createTempFile("sizeBasedTriggerTest", ".log");
        tempFile.deleteOnExit();

        // Write 5 KB of data – below the 10 KB threshold.
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(new byte[5 * 1024]); // 5 KB
            fos.flush();
        }

        // Configure the policy with a 10 KB max file size.
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        policy.setMaxFileSize(FileSize.valueOf("10KB"));
        policy.start();

        // The file is smaller than the limit → no triggering.
        assertFalse("Policy should not trigger for a file smaller than the limit",
                policy.isTriggeringEvent(tempFile, null));

        // Append another 6 KB, making the total size 11 KB (> 10 KB).
        try (FileOutputStream fos = new FileOutputStream(tempFile, true)) {
            fos.write(new byte[6 * 1024]); // 6 KB
            fos.flush();
        }

        // Now the file exceeds the limit → triggering should occur.
        assertTrue("Policy should trigger for a file larger than the limit",
                policy.isTriggeringEvent(tempFile, null));

        policy.stop();
    }
}
