package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;   // <-- added import

public class FileFilterUtil_filesInFolderMatchingStemRegex_5_SBDTest {

    @Test
    public void testFilesInFolderMatchingStemRegex() throws IOException {
        // ---------- Setup temporary directory with files ----------
        Path tempDir = Files.createTempDirectory("ffur_test");
        File dir = tempDir.toFile();

        // files that should match the regex
        Files.createFile(tempDir.resolve("log-2023-01-01.txt"));
        Files.createFile(tempDir.resolve("log-2023-01-02.txt"));
        // file that should NOT match
        Files.createFile(tempDir.resolve("readme.md"));

        // ---------- Normal case: matching files ----------
        File[] matched = FileFilterUtil.filesInFolderMatchingStemRegex(dir, "log-.*\\.txt");
        assertNotNull(matched);
        List<String> matchedNames = Arrays.stream(matched)
                                          .map(File::getName)
                                          .collect(Collectors.toList());
        assertThat(matchedNames,
                Matchers.containsInAnyOrder("log-2023-01-01.txt", "log-2023-01-02.txt"));

        // ---------- Edge case 1: null file argument ----------
        File[] nullResult = FileFilterUtil.filesInFolderMatchingStemRegex(null, ".*");
        assertNotNull(nullResult);
        assertEquals(0, nullResult.length);

        // ---------- Edge case 2: argument is a regular file, not a directory ----------
        Path regularFilePath = Files.createTempFile("regular", ".txt");
        File regularFile = regularFilePath.toFile();
        File[] notDirResult = FileFilterUtil.filesInFolderMatchingStemRegex(regularFile, ".*");
        assertNotNull(notDirResult);
        assertEquals(0, notDirResult.length);

        // ---------- Cleanup ----------
        // Delete the temporary directory tree
        try (Stream<Path> walk = Files.walk(tempDir)) {
            walk.sorted(Comparator.reverseOrder())
                .map(Path::toFile)
                .forEach(File::delete);
        }
        // Delete the regular temporary file
        Files.deleteIfExists(regularFilePath);
    }
}
