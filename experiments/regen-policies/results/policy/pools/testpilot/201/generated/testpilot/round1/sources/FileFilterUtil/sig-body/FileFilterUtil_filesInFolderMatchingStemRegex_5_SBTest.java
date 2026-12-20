package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;

import java.io.File;
import java.nio.file.*;
import java.util.Arrays;
import java.util.Comparator;

public class FileFilterUtil_filesInFolderMatchingStemRegex_5_SBTest {

    @Test
    public void testFilesInFolderMatchingStemRegex() throws Exception {
        // Prepare a temporary directory with a few files
        Path tempDir = Files.createTempDirectory("ffu_test_dir");
        File dirFile = tempDir.toFile();

        Path log1 = Files.createFile(tempDir.resolve("log-2021-01.txt"));
        Path log2 = Files.createFile(tempDir.resolve("log-2021-02.txt"));
        Path other = Files.createFile(tempDir.resolve("data.txt"));

        // Prepare a regular file (not a directory) to test the non‑directory branch
        Path notDirPath = Files.createTempFile("ffu_not_dir", ".txt");
        File notDirFile = notDirPath.toFile();

        try {
            // 1. Null argument → empty array
            File[] nullResult = FileFilterUtil.filesInFolderMatchingStemRegex(null, ".*");
            assertEquals(0, nullResult.length);

            // 2. Argument is a file, not a directory → empty array
            File[] notDirResult = FileFilterUtil.filesInFolderMatchingStemRegex(notDirFile, ".*");
            assertEquals(0, notDirResult.length);

            // 3. Valid directory with a regex that matches two of the three files
            File[] matched = FileFilterUtil.filesInFolderMatchingStemRegex(dirFile, "log-.*\\.txt");
            assertEquals(2, matched.length);
            assertThat(
                Arrays.asList(matched),
                containsInAnyOrder(log1.toFile(), log2.toFile())
            );

            // 4. Regex that matches nothing → empty array
            File[] none = FileFilterUtil.filesInFolderMatchingStemRegex(dirFile, "nomatch.*");
            assertEquals(0, none.length);
        } finally {
            // Clean up temporary files and directories
            Files.walk(tempDir)
                 .sorted(Comparator.reverseOrder())
                 .map(Path::toFile)
                 .forEach(File::delete);
            Files.deleteIfExists(notDirPath);
        }
    }
}
