package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileFilterUtil#findHighestCounter(File[], String)}.
 * The test creates a temporary directory with a mixture of files whose names
 * either match or do not match the supplied regular expression. It then verifies
 * that the method returns the highest numeric counter found, or {@code 0} when
 * no file matches.
 */
public class FileFilterUtil_findHighestCounter_6_STest {

    @Test
    public void testFindHighestCounter() throws IOException {
        // -----------------------------------------------------------------
        // 1. Set up a temporary directory with a known set of files.
        // -----------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("findHighestCounterTest");
        // Files that should be recognised by the regex "log-(\\d+)\\.txt"
        Files.createFile(tempDir.resolve("log-1.txt"));
        Files.createFile(tempDir.resolve("log-2.txt"));
        // Files that should be ignored (different pattern or no numeric part)
        Files.createFile(tempDir.resolve("log-abc.txt"));
        Files.createFile(tempDir.resolve("other.log"));
        // Collect all files in the directory
        File[] allFiles = tempDir.toFile().listFiles();
        assertNotNull("Temporary directory should contain files", allFiles);
        // -----------------------------------------------------------------
        // 2. Invoke the method under test.
        // -----------------------------------------------------------------
        int highest = FileFilterUtil.findHighestCounter(allFiles, "log-(\\d+)\\.txt");
        // -----------------------------------------------------------------
        // 3. Verify that the highest counter (2) is returned.
        // -----------------------------------------------------------------
        assertEquals("The highest counter extracted from matching files should be 2", 2, highest);

        // -----------------------------------------------------------------
        // 4. Verify the behaviour when no files match the pattern.
        // -----------------------------------------------------------------
        int none = FileFilterUtil.findHighestCounter(new File[0], "log-(\\d+)\\.txt");
        assertEquals("When no files are supplied the result should be 0", 0, none);
    }
}
