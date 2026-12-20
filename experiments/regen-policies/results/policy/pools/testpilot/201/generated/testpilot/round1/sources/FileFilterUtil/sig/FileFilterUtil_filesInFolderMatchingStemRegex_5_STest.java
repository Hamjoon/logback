package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

public class FileFilterUtil_filesInFolderMatchingStemRegex_5_STest {

    @Test
    public void testFilesInFolderMatchingStemRegex() throws IOException {
        // Create a temporary directory
        Path tempDirPath = Files.createTempDirectory("ffu_test");
        File tempDir = tempDirPath.toFile();

        // Create files: two that match the regex and one that does not
        File matchingFile1 = new File(tempDir, "log-20210101.txt");
        File matchingFile2 = new File(tempDir, "log-20210102.txt");
        File nonMatchingFile = new File(tempDir, "data-20210101.txt");

        // Ensure the files exist
        assertTrue(matchingFile1.createNewFile());
        assertTrue(matchingFile2.createNewFile());
        assertTrue(nonMatchingFile.createNewFile());

        try {
            // Invoke the method under test
            File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(
                    tempDir,
                    "log-\\d{8}"   // stem regex: matches "log-" followed by 8 digits
            );

            // Verify that only the two matching files are returned (order is not guaranteed)
            assertNotNull(result);
            assertEquals(2, result.length);
            assertThat(
                    Arrays.asList(result),
                    Matchers.containsInAnyOrder(matchingFile1, matchingFile2)
            );
        } finally {
            // Clean up: delete files and directory
            matchingFile1.delete();
            matchingFile2.delete();
            nonMatchingFile.delete();
            tempDir.delete();
        }
    }
}
