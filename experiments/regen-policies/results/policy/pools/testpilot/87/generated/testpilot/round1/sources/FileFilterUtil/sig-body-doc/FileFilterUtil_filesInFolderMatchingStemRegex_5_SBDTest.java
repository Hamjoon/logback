package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link FileFilterUtil#filesInFolderMatchingStemRegex(File, String)}.
 */
public class FileFilterUtil_filesInFolderMatchingStemRegex_5_SBDTest {

    @Test
    public void testFilesInFolderMatchingStemRegex() throws IOException {
        // 1. Normal directory with matching / non‑matching files
        File tempDir = Files.createTempDirectory("ffutil_test").toFile();
        tempDir.deleteOnExit();

        File f1 = new File(tempDir, "log-2021.txt");
        File f2 = new File(tempDir, "log-2022.txt");
        File f3 = new File(tempDir, "data.bin");
        assertTrue(f1.createNewFile());
        assertTrue(f2.createNewFile());
        assertTrue(f3.createNewFile());

        // regex that matches only the two log files
        String regex = "log-\\d{4}\\.txt";

        File[] matched = FileFilterUtil.filesInFolderMatchingStemRegex(tempDir, regex);
        List<File> matchedList = Arrays.asList(matched);

        assertThat("Should return exactly the two log files",
                matchedList,
                Matchers.containsInAnyOrder(f1, f2));

        // 2. Null directory argument → empty array
        File[] nullResult = FileFilterUtil.filesInFolderMatchingStemRegex(null, ".*");
        assertNotNull(nullResult);
        assertEquals(0, nullResult.length);

        // 3. Argument is a regular file (not a directory) → empty array
        File regularFile = Files.createTempFile("regular", ".txt").toFile();
        regularFile.deleteOnExit();
        File[] notDirResult = FileFilterUtil.filesInFolderMatchingStemRegex(regularFile, ".*");
        assertNotNull(notDirResult);
        assertEquals(0, notDirResult.length);
    }
}
