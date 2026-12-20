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

/**
 * Tests {@link FileFilterUtil#filesInFolderMatchingStemRegex(File, String)}.
 */
public class FileFilterUtil_filesInFolderMatchingStemRegex_5_STest {

    @Test
    public void testFilesInFolderMatchingStemRegex() throws IOException {
        // ----- set up a temporary directory with a known set of files -----
        Path tempDir = Files.createTempDirectory("ffu-test-");
        try {
            // files that should match the regex
            File f1 = Files.createFile(tempDir.resolve("log-20210101.txt")).toFile();
            File f2 = Files.createFile(tempDir.resolve("log-20210102.txt")).toFile();
            // files that must NOT match
            Files.createFile(tempDir.resolve("log-20210101.bak"));
            Files.createFile(tempDir.resolve("other.txt"));
            Files.createFile(tempDir.resolve("random.log"));

            // ----- invoke the method under test -----
            // we pass any existing file from the directory as the first argument;
            // only its parent folder is used by the implementation.
            // NOTE: the regex must match the *stem* (file name without extension)
            File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(f1,
                    "log-\\d{8}");

            // ----- verify the result -----
            // Expect exactly the two *.txt log files, order is not guaranteed.
            assertNotNull("Result must not be null", result);
            assertEquals("Exactly two files should match", 2, result.length);

            // Convert to a set of file names for easier assertion
            String[] names = Arrays.stream(result).map(File::getName).toArray(String[]::new);
            assertThat("Result must contain the expected file names",
                    names, Matchers.arrayContainingInAnyOrder("log-20210101.txt", "log-20210102.txt"));
        } finally {
            // ----- clean up the temporary directory -----
            // Delete all files and the directory itself.
            Files.walk(tempDir)
                 .map(Path::toFile)
                 .forEach(File::delete);
        }
    }
}
