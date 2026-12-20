package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests the {@link SizeBasedTriggeringPolicy#isTriggeringEvent(File, Object)} method.
 * The test creates temporary files of known size and verifies that the policy
 * correctly decides whether a rollover should be triggered based on the configured
 * {@code maxFileSize}.
 */
public class SizeBasedTriggeringPolicy_isTriggeringEvent_2_STest {

    @Test
    public void testIsTriggeringEvent() throws IOException {
        // Create a policy with a very small max file size (10 bytes)
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        policy.setMaxFileSize(new FileSize(10L));
        policy.start(); // must be started before use

        // ---- case 1: file larger than maxFileSize -> should trigger ----
        Path largeFilePath = Files.createTempFile("large", ".log");
        try (FileOutputStream out = new FileOutputStream(largeFilePath.toFile())) {
            // write 20 bytes (greater than the 10‑byte threshold)
            out.write(new byte[20]);
        }
        File largeFile = largeFilePath.toFile();
        assertTrue("Policy should trigger for file larger than maxFileSize",
                policy.isTriggeringEvent(largeFile, null));

        // ---- case 2: file smaller than maxFileSize -> should NOT trigger ----
        Path smallFilePath = Files.createTempFile("small", ".log");
        try (FileOutputStream out = new FileOutputStream(smallFilePath.toFile())) {
            // write 5 bytes (less than the 10‑byte threshold)
            out.write(new byte[5]);
        }
        File smallFile = smallFilePath.toFile();
        assertFalse("Policy should not trigger for file smaller than maxFileSize",
                policy.isTriggeringEvent(smallFile, null));

        // Clean up temporary files
        Files.deleteIfExists(largeFilePath);
        Files.deleteIfExists(smallFilePath);
    }
}
