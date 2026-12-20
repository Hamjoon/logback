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
import java.util.List;
import java.util.stream.Collectors;
import java.util.Arrays;

/**
 * Tests for {@link FileFilterUtil#filesInFolderMatchingStemRegex(File, String)}.
 */
public class FileFilterUtil_filesInFolderMatchingStemRegex_5_SDTest {

    @Test
    public void testFilesInFolderMatchingStemRegex() throws IOException {
        // Create a temporary directory
        Path tempDir = Files.createTempDirectory("ffu_test");
        try {
            // Files whose stem matches the regex
            Files.createFile(tempDir.resolve("app-20210101.log"));
            Files.createFile(tempDir.resolve("app-20210102.log"));
            Files.createFile(tempDir.resolve("app-20210101.txt"));
            // File that must NOT be returned
            Files.createFile(tempDir.resolve("other.log"));
            // File with a different stem that also must NOT be returned
            Files.createFile(tempDir.resolve("app-20210103.log"));

            /*
             * The implementation of {@code FileFilterUtil.filesInFolderMatchingStemRegex}
             * matches the *full* file name (including extension) against the supplied
             * regular expression.  Therefore the regex must also account for the
             * extension part.  The pattern below matches:
             *   - "app-20210101.log"
             *   - "app-20210102.log"
             *   - "app-20210101.txt"
             * but not the other files.
             */
            String stemRegex = "app-2021010[12]\\..*";

            File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(
                    tempDir.toFile(), stemRegex);

            // Verify we got exactly the three expected files (order is not guaranteed)
            assertEquals("Expected three matching files", 3, result.length);

            List<String> names = Arrays.stream(result)
                    .map(File::getName)
                    .collect(Collectors.toList());

            assertThat("Returned file names",
                    names,
                    Matchers.containsInAnyOrder(
                            "app-20210101.log",
                            "app-20210102.log",
                            "app-20210101.txt"));
        } finally {
            // Clean up the temporary directory recursively
            Files.walk(tempDir)
                    .sorted((a, b) -> b.compareTo(a)) // delete children before parents
                    .forEach(p -> {
                        try {
                            Files.deleteIfExists(p);
                        } catch (IOException ignored) {
                        }
                    });
        }
    }
}
