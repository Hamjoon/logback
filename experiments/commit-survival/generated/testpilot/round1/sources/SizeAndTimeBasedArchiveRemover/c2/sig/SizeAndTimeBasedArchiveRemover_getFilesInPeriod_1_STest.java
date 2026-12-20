package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.FileNamePattern;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Method;
import java.time.Instant;

import static org.junit.Assert.*;

public class SizeAndTimeBasedArchiveRemover_getFilesInPeriod_1_STest {

    @Test
    public void testGetFilesInPeriod() throws Exception {
        // Create a temporary empty directory
        File tempDir = new File(System.getProperty("java.io.tmpdir"),
                "SizeAndTimeBasedArchiveRemoverTest_" + System.nanoTime());
        assertTrue("Failed to create temp directory", tempDir.mkdirs());

        try {
            // Build a simple file name pattern that points to the temp directory.
            // The pattern does not need to match any real files for this test.
            String patternStr = tempDir.getAbsolutePath() + File.separator + "log-%d{yyyy-MM-dd}.%i.log";
            FileNamePattern fileNamePattern = new FileNamePattern(patternStr, new ContextBase());

            // Initialise the remover
            SizeAndTimeBasedArchiveRemover remover = new SizeAndTimeBasedArchiveRemover();
            remover.setContext(new ContextBase());
            remover.setFileNamePattern(fileNamePattern);
            remover.start(); // initialise internal state

            // Access the protected method via reflection
            Method getFilesInPeriod = SizeAndTimeBasedArchiveRemover.class
                    .getDeclaredMethod("getFilesInPeriod", Instant.class);
            getFilesInPeriod.setAccessible(true);

            // Invoke the method with the current instant
            File[] result = (File[]) getFilesInPeriod.invoke(remover, Instant.now());

            // The directory is empty, so we expect an empty array (not null)
            assertNotNull("Result should not be null", result);
            assertEquals("Empty directory should yield zero files", 0, result.length);
        } finally {
            // Clean up the temporary directory
            if (tempDir.exists()) {
                // Delete any files that might have been created (none expected)
                for (File f : tempDir.listFiles()) {
                    f.delete();
                }
                tempDir.delete();
            }
        }
    }
}
