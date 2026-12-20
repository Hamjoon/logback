package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * Tests for {@link SizeBasedTriggeringPolicy#setMaxFileSize(FileSize)}.
 */
public class SizeBasedTriggeringPolicy_setMaxFileSize_4_STest {

    @Test
    public void testSetMaxFileSize() throws IOException {
        // Create the policy instance
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();

        // Define a new max file size and set it
        FileSize newMax = new FileSize(15L); // 15 bytes
        policy.setMaxFileSize(newMax);

        // Verify that the internal maxFileSize was updated
        assertEquals("maxFileSize should be updated by setMaxFileSize", newMax, policy.getMaxFileSize());

        // Prepare a temporary file that exceeds the new max size
        File largerFile = File.createTempFile("larger", ".log");
        try (FileOutputStream fos = new FileOutputStream(largerFile)) {
            // write 20 bytes (>15)
            fos.write(new byte[20]);
        }

        // Prepare a temporary file that is below the new max size
        File smallerFile = File.createTempFile("smaller", ".log");
        try (FileOutputStream fos = new FileOutputStream(smallerFile)) {
            // write 10 bytes (<15)
            fos.write(new byte[10]);
        }

        // The policy must be started before it can be used
        policy.start();

        // The larger file should trigger a rollover
        assertTrue("File larger than maxFileSize should trigger rollover",
                policy.isTriggeringEvent(largerFile, new Object()));

        // The smaller file should NOT trigger a rollover
        assertFalse("File smaller than maxFileSize should not trigger rollover",
                policy.isTriggeringEvent(smallerFile, new Object()));

        // Clean up temporary files
        largerFile.delete();
        smallerFile.delete();
    }
}
