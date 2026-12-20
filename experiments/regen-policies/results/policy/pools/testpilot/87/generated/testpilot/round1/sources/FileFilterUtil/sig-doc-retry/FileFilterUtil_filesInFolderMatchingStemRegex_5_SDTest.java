package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Tests {@link FileFilterUtil#filesInFolderMatchingStemRegex(File, String)}.
 */
public class FileFilterUtil_filesInFolderMatchingStemRegex_5_SDTest {

    @Test
    public void testFilesInFolderMatchingStemRegex() throws IOException {
        // ------------------------------------------------------------
        // 1) Set up a temporary directory with a known set of files.
        // ------------------------------------------------------------
        Path tempDir = Files.createTempDirectory("ffu-test-");
        try {
            // files whose stem is "app-2021"
            Path f1 = Files.createFile(tempDir.resolve("app-2021.log"));
            Path f2 = Files.createFile(tempDir.resolve("app-2021.txt"));
            // files that must NOT be matched
            Files.createFile(tempDir.resolve("app-2020.log"));
            Files.createFile(tempDir.resolve("service-2021.log"));
            Files.createFile(tempDir.resolve("README")); // no extension

            // ------------------------------------------------------------
            // 2) Invoke the method under test.
            // ------------------------------------------------------------
            // The utility expects a regular expression that matches the *stem* of the file.
            // To also match any extension we need to allow any characters after the stem.
            File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(
                    tempDir.toFile(),
                    "app-2021.*"               // stem regex with wildcard for extension
            );

            // ------------------------------------------------------------
            // 3) Verify the result.
            // ------------------------------------------------------------
            assertNotNull("Result must not be null", result);
            // we expect exactly the two files whose stem is "app-2021"
            assertEquals("Exactly two files should match the stem regex", 2, result.length);

            // Convert to a Set of absolute paths for easy comparison
            Set<String> resultPaths = Arrays.stream(result)
                    .map(File::getAbsolutePath)
                    .collect(Collectors.toSet());

            assertTrue("Result must contain app-2021.log",
                    resultPaths.contains(f1.toAbsolutePath().toString()));
            assertTrue("Result must contain app-2021.txt",
                    resultPaths.contains(f2.toAbsolutePath().toString()));
        } finally {
            // ------------------------------------------------------------
            // 4) Clean up the temporary files/directories.
            // ------------------------------------------------------------
            Files.walk(tempDir)
                 .sorted((p1, p2) -> p2.compareTo(p1)) // delete children before parent
                 .forEach(p -> {
                     try {
                         Files.deleteIfExists(p);
                     } catch (IOException ignored) {
                     }
                 });
        }
    }
}
