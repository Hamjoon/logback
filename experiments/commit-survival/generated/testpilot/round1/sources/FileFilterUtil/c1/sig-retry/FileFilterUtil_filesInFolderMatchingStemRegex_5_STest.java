package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Set;
import java.util.stream.Collectors;

public class FileFilterUtil_filesInFolderMatchingStemRegex_5_STest {

    @Test
    public void testFilesInFolderMatchingStemRegex() throws IOException {
        // Create a temporary directory
        Path tempDir = Files.createTempDirectory("filefilterutil-test");
        try {
            // Create files with various stems and extensions
            Files.createFile(tempDir.resolve("app-20210101.log"));
            Files.createFile(tempDir.resolve("app-20210102.log"));
            Files.createFile(tempDir.resolve("app-20210101.txt"));
            Files.createFile(tempDir.resolve("other-20210101.log"));
            Files.createFile(tempDir.resolve("randomfile"));

            // Define a stem regex that matches "app-<8 digits>"
            String stemRegex = "app-\\d{8}";

            // Invoke the method under test
            File[] result = FileFilterUtil.filesInFolderMatchingStemRegex(
                    tempDir.toFile(), stemRegex);

            // Convert result to a set of file names for easy assertion
            var resultNames = Arrays.stream(result)
                    .map(File::getName)
                    .collect(Collectors.toSet());

            // Expected file names (stem matches, regardless of extension)
            var expectedNames = Set.of(
                    "app-20210101.log",
                    "app-20210102.log",
                    "app-20210101.txt"
            );

            // Verify that the result contains exactly the expected files
            assertThat("Number of matched files", result.length, is(3));
            assertThat("Matched file names", resultNames, containsInAnyOrder(expectedNames.toArray()));
        } finally {
            // Clean up the temporary directory recursively
            Files.walk(tempDir)
                    .sorted(Comparator.reverseOrder())
                    .map(Path::toFile)
                    .forEach(File::delete);
        }
    }
}
