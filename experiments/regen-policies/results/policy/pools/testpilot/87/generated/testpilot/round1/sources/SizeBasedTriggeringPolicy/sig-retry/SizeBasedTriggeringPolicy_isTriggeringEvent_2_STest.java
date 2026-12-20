package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import static org.junit.Assert.*;

public class SizeBasedTriggeringPolicy_isTriggeringEvent_2_STest {

    @Test
    public void testIsTriggeringEvent() throws IOException {
        // Create a temporary file that will act as the active log file
        File tempFile = File.createTempFile("sizeBasedTriggerTest", ".log");
        tempFile.deleteOnExit();

        // Initialise the policy with a 10KB threshold
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        // SizeBasedTriggeringPolicy needs a context and the file name it will monitor
        policy.setContext(new ContextBase());
        policy.setFileName(tempFile.getAbsolutePath());
        policy.setMaxFileSize(FileSize.valueOf("10KB"));
        policy.start();

        // -----------------------------------------------------------------
        // 1) Write 5KB (below the threshold) and verify that the policy does NOT trigger
        // -----------------------------------------------------------------
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            byte[] fiveKB = new byte[5 * 1024];
            out.write(fiveKB);
            out.flush();
        }
        assertFalse("Policy should not trigger for file size < 10KB",
                policy.isTriggeringEvent(tempFile, null));

        // -----------------------------------------------------------------
        // 2) Append another 6KB (total 11KB, above the threshold) and verify that the policy DOES trigger
        // -----------------------------------------------------------------
        try (FileOutputStream out = new FileOutputStream(tempFile, true)) {
            byte[] sixKB = new byte[6 * 1024];
            out.write(sixKB);
            out.flush();
        }
        assertTrue("Policy should trigger for file size >= 10KB",
                policy.isTriggeringEvent(tempFile, null));

        // Clean‑up
        policy.stop();
        assertTrue("Temporary file should be deletable", tempFile.delete());
    }
}
