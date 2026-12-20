package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileFilterUtil#extractCounter(File, String)}.
 */
public class FileFilterUtil_extractCounter_7_STest {

    @Test
    public void testExtractCounter() throws IOException {
        // Create a temporary directory for the test files
        Path tempDir = Files.createTempDirectory("ffu-test");
        tempDir.toFile().deleteOnExit();

        // 1️⃣ File whose name contains a numeric counter that matches the stem regex
        File matchingFile = new File(tempDir.toFile(), "app.log.42");
        assertTrue("Failed to create test file", matchingFile.createNewFile());
        matchingFile.deleteOnExit();

        // The regex must match the part of the filename *before* the counter.
        // Here the stem ends with a literal dot, therefore we escape the dot.
        int counter = FileFilterUtil.extractCounter(matchingFile, "app\\.log\\.");
        assertEquals("The extracted counter should be 42", 42, counter);

        // 2️⃣ File whose name does NOT contain a numeric counter after the stem regex
        File nonMatchingFile = new File(tempDir.toFile(), "app.log");
        assertTrue("Failed to create test file", nonMatchingFile.createNewFile());
        nonMatchingFile.deleteOnExit();

        // For a file without a trailing dot we must use a regex that matches the whole name.
        // Using "app\\.log" (without the final escaped dot) satisfies the method’s requirement
        // that the regex matches the filename, while still allowing the method to return -1
        // when no numeric suffix is present.
        int noCounter = FileFilterUtil.extractCounter(nonMatchingFile, "app\\.log");
        assertEquals("When no counter is present, the method should return -1", -1, noCounter);
    }
}
