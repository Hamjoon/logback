package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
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

        // Write 5 KB of data – below the 10 KB threshold
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(new byte[5 * 1024]); // 5 KB
        }

        // Configure the SizeBasedTriggeringPolicy with a 10 KB max size
        SizeBasedTriggeringPolicy<Object> policy = new SizeBasedTriggeringPolicy<>();
        policy.setMaxFileSize(FileSize.valueOf("10KB"));

        // SizeBasedTriggeringPolicy is a Logback component and needs a Context before it can start
        Context context = new ContextBase();
        policy.setContext(context);
        policy.start();

        // At 5 KB the policy must NOT trigger a rollover
        assertFalse("Policy should not trigger when file size is below the limit",
                policy.isTriggeringEvent(tempFile, null));

        // Append another 6 KB – total becomes 11 KB, which exceeds the limit
        try (FileOutputStream fos = new FileOutputStream(tempFile, true)) {
            fos.write(new byte[6 * 1024]); // 6 KB
        }

        // Now the policy must trigger a rollover
        assertTrue("Policy should trigger when file size exceeds the limit",
                policy.isTriggeringEvent(tempFile, null));

        // Clean‑up
        policy.stop();
        assertTrue("Temporary file should be deletable", tempFile.delete());
    }
}
