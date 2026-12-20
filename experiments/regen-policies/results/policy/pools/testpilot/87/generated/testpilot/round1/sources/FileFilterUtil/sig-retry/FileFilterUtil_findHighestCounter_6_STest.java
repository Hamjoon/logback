package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileFilterUtil#findHighestCounter(File[], String)}.
 */
public class FileFilterUtil_findHighestCounter_6_STest {

    @Test
    public void testFindHighestCounter() throws Exception {
        // Create a temporary directory to hold test files
        Path tempDir = Files.createTempDirectory("ffu_test");
        try {
            // Matching files with numeric counters
            Files.createFile(tempDir.resolve("app.log.1"));
            Files.createFile(tempDir.resolve("app.log.2"));
            Files.createFile(tempDir.resolve("app.log.10"));
            // A non‑matching file that should be ignored by the test (it will not be passed to the method)
            Files.createFile(tempDir.resolve("app.log.txt"));

            // The stem regex contains a capturing group for the numeric counter
            String stemRegex = "app\\.log\\.(\\d+)";

            // Filter only the files that actually match the regex – the method expects all supplied files to match
            File[] matchingFiles = tempDir.toFile().listFiles((dir, name) -> name.matches(stemRegex));
            assertNotNull("Directory listing should not be null", matchingFiles);
            assertEquals("There should be exactly three matching files", 3, matchingFiles.length);

            // Verify that the highest counter (10) is correctly identified
            int highest = FileFilterUtil.findHighestCounter(matchingFiles, stemRegex);
            assertEquals("The highest counter should be 10", 10, highest);

            // Verify the behaviour when no files are supplied – the method should return -1
            int none = FileFilterUtil.findHighestCounter(new File[0], stemRegex);
            assertEquals("When no files are supplied the result should be -1", -1, none);
        } finally {
            // Clean up the temporary files and directory
            File[] leftovers = tempDir.toFile().listFiles();
            if (leftovers != null) {
                for (File f : leftovers) {
                    f.delete();
                }
            }
            tempDir.toFile().delete();
        }
    }
}
