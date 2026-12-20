package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.FileOutputStream;

/**
 * Tests for {@link SizeAndTimeBasedFNATP#isTriggeringEvent(File, Object)}.
 *
 * The test verifies that the method returns {@code true} when the active file size
 * exceeds the configured {@code maxFileSize} and {@code false} otherwise.
 */
public class SizeAndTimeBasedFNATP_isTriggeringEvent_4_STest {

    @Test
    public void testIsTriggeringEvent() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a temporary file whose size exceeds the configured limit.
        // -----------------------------------------------------------------
        File largeFile = File.createTempFile("largeLog", ".txt");
        largeFile.deleteOnExit();
        try (FileOutputStream fos = new FileOutputStream(largeFile)) {
            // write 200 bytes
            fos.write(new byte[200]);
        }

        // -----------------------------------------------------------------
        // Prepare a temporary file whose size is below the configured limit.
        // -----------------------------------------------------------------
        File smallFile = File.createTempFile("smallLog", ".txt");
        smallFile.deleteOnExit();
        try (FileOutputStream fos = new FileOutputStream(smallFile)) {
            // write 50 bytes
            fos.write(new byte[50]);
        }

        // -----------------------------------------------------------------
        // Configure the SizeAndTimeBasedFNATP instance.
        // -----------------------------------------------------------------
        SizeAndTimeBasedFNATP<Object> policy = new SizeAndTimeBasedFNATP<>();

        // a Context is required for the policy
        ContextBase context = new ContextBase();
        policy.setContext(context);

        // set a dummy file name pattern (the constructor of FileNamePattern needs the context)
        policy.setFileNamePattern(new FileNamePattern("test-%d{yyyy-MM-dd}.%i.log", context));

        // set the max file size to 100 bytes
        policy.setMaxFileSize(new FileSize(100));

        // start the policy (this will set the internal 'started' flag)
        policy.start();

        // -----------------------------------------------------------------
        // Verify that a file larger than the limit triggers a rollover.
        // -----------------------------------------------------------------
        assertTrue("File larger than maxFileSize should trigger rollover",
                policy.isTriggeringEvent(largeFile, new Object()));

        // -----------------------------------------------------------------
        // Verify that a file smaller than the limit does NOT trigger a rollover.
        // -----------------------------------------------------------------
        assertFalse("File smaller than maxFileSize should NOT trigger rollover",
                policy.isTriggeringEvent(smallFile, new Object()));
    }
}
