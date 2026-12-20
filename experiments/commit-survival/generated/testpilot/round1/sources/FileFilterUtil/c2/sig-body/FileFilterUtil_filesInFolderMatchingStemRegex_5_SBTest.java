package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

public class FileFilterUtil_filesInFolderMatchingStemRegex_5_SBTest {

    @Test
    public void testFilesInFolderMatchingStemRegex() throws IOException {
        // ----- scenario 1: normal directory with matching / non‑matching files -----
        Path tempDir = Files.createTempDirectory("ffuTestDir");
        try {
            // create files
            Files.createFile(tempDir.resolve("log-2021.txt"));
            Files.createFile(tempDir.resolve("log-2022.txt"));
            Files.createFile(tempDir.resolve("data.bin"));
            // regex that matches only the log files
            String regex = "log-\\d{4}\\.txt";

            File[] matched = FileFilterUtil.filesInFolderMatchingStemRegex(tempDir.toFile(), regex);
            // extract just the file names for easier assertion
            List<String> matchedNames = Arrays.stream(matched)
                                              .map(File::getName)
                                              .toList();

            assertThat("Should return exactly the two log files",
                       matchedNames,
                       Matchers.containsInAnyOrder("log-2021.txt", "log-2022.txt"));
        } finally {
            // clean up the temporary directory recursively
            Files.walk(tempDir)
                 .sorted((p1, p2) -> p2.compareTo(p1)) // delete children before parents
                 .forEach(p -> p.toFile().delete());
        }

        // ----- scenario 2: null file argument -----
        File[] nullResult = FileFilterUtil.filesInFolderMatchingStemRegex(null, ".*");
        assertEquals("Null folder should yield empty array", 0, nullResult.length);

        // ----- scenario 3: file that exists but is not a directory -----
        Path tempFile = Files.createTempFile("ffuTestFile", ".tmp");
        try {
            File[] notDirResult = FileFilterUtil.filesInFolderMatchingStemRegex(tempFile.toFile(), ".*");
            assertEquals("Non‑directory should yield empty array", 0, notDirResult.length);
        } finally {
            tempFile.toFile().delete();
        }
    }
}
