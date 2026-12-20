package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.arrayContainingInAnyOrder;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileFilterUtil#filesInFolderMatchingStemRegex(File, String)}.
 */
public class FileFilterUtil_filesInFolderMatchingStemRegex_5_SDTest {

    @Test
    public void testFilesInFolderMatchingStemRegex() throws IOException {
        // Create a temporary directory
        Path tempDir = Files.createTempDirectory("ffu_test");
        try {
            // Create a mixture of files
            Path log1 = Files.createFile(tempDir.resolve("log-2021-01-01.txt"));
            Path log2 = Files.createFile(tempDir.resolve("log-2021-01-02.txt"));
            Path data = Files.createFile(tempDir.resolve("data-2021-01-01.txt"));
            Path readme = Files.createFile(tempDir.resolve("README"));

            // The regex should match only the two "log-*.txt" files
            String stemRegex = "log-.*\\.txt";

            File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(
                    tempDir.toFile(), stemRegex);

            // Verify that the result contains exactly the expected files, order independent
            assertNotNull("Result must not be null", result);
            assertThat("Unexpected files returned",
                    result,
                    arrayContainingInAnyOrder(log1.toFile(), log2.toFile()));
        } finally {
            // Clean up the temporary files and directory
            Files.walk(tempDir)
                 .map(Path::toFile)
                 .forEach(File::delete);
        }
    }
}
