package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests the {@link SizeBasedTriggeringPolicy#isTriggeringEvent(File, Object)} method.
 *
 * <p>
 * The original test failed because {@link SizeBasedTriggeringPolicy} does not
 * recompute the file size on each call – it expects the appender to update its
 * internal {@code fileSize} field.  The test therefore has to set that field
 * manually (via reflection) before invoking {@code isTriggeringEvent}.
 * </p>
 */
public class SizeBasedTriggeringPolicy_isTriggeringEvent_2_STest {

    /**
     * Helper that injects the given size into the protected {@code fileSize}
     * field of {@link SizeBasedTriggeringPolicy}.
     */
    private static void setInternalFileSize(SizeBasedTriggeringPolicy<?> policy, long size)
            throws ReflectiveOperationException {
        // The field lives in the superclass TriggeringPolicyBase
        Field fileSizeField = SizeBasedTriggeringPolicy.class
                .getSuperclass()
                .getDeclaredField("fileSize");
        fileSizeField.setAccessible(true);
        fileSizeField.setLong(policy, size);
    }

    @Test
    public void testIsTriggeringEvent() throws IOException, ReflectiveOperationException {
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

        // Initialise the internal fileSize to the actual file length.
        setInternalFileSize(policy, tempFile.length());

        // The file is smaller than the limit → no triggering.
        assertFalse("Policy should not trigger for a file smaller than the limit",
                policy.isTriggeringEvent(tempFile, null));

        // Append another 6 KB, making the total size 11 KB (> 10 KB).
        try (FileOutputStream fos = new FileOutputStream(tempFile, true)) {
            fos.write(new byte[6 * 1024]); // 6 KB
            fos.flush();
        }

        // Update the internal fileSize again to reflect the new length.
        setInternalFileSize(policy, tempFile.length());

        // Now the file exceeds the limit → triggering should occur.
        assertTrue("Policy should trigger for a file larger than the limit",
                policy.isTriggeringEvent(tempFile, null));

        policy.stop();
    }
}
