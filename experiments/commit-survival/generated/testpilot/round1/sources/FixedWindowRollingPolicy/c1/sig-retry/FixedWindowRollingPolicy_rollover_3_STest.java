package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.IntegerTokenConverter;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link FixedWindowRollingPolicy#rollover()} method.
 */
public class FixedWindowRollingPolicy_rollover_3_STest {

    @Test
    public void testRollover() throws Exception {
        // Create a temporary directory that will hold the log files.
        File tempDir = Files.createTempDirectory("ffrpTest").toFile();
        try {
            // The active log file that the rolling policy will work on.
            File activeFile = new File(tempDir, "app.log");
            // Write a known payload into the active file.
            Files.write(activeFile.toPath(), "hello".getBytes(StandardCharsets.UTF_8));

            // Configure the FixedWindowRollingPolicy.
            FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();
            policy.setContext(new ContextBase());
            // Pattern must contain the %i token; we use an absolute path to avoid cwd issues.
            policy.setFileNamePattern(new File(tempDir, "app.%i.log").getAbsolutePath());
            policy.setMaxIndex(3);               // window size
            // The parent (active) file that will be rolled over.
            policy.setParentFile(activeFile);
            policy.start();                      // initialise internal state

            // Perform the rollover.
            policy.rollover();

            // After rollover we expect a file named app.1.log containing the original content.
            File rolledFile = new File(tempDir, "app.1.log");
            assertTrue("Rolled file should exist", rolledFile.exists());
            String rolledContent = new String(Files.readAllBytes(rolledFile.toPath()), StandardCharsets.UTF_8);
            assertEquals("Rolled file should contain the original content", "hello", rolledContent);

            // The active file must be recreated (or truncated) and be empty.
            assertTrue("Active file should still exist after rollover", activeFile.exists());
            assertEquals("Active file should be empty after rollover", 0L, activeFile.length());
        } finally {
            // Clean up the temporary directory recursively.
            deleteRecursively(tempDir);
        }
    }

    /** Utility method to delete a directory tree. */
    private static void deleteRecursively(File file) {
        if (file == null || !file.exists()) {
            return;
        }
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        file.delete();
    }
}
