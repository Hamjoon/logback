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
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link FileFilterUtil#filesInFolderMatchingStemRegex(File, String)}.
 */
public class FileFilterUtil_filesInFolderMatchingStemRegex_5_SBTest {

    @Test
    public void testFilesInFolderMatchingStemRegex() throws IOException {
        // 1. Prepare a temporary directory with a mix of matching and non‑matching files.
        Path tempDirPath = Files.createTempDirectory("ffu_test_dir");
        File tempDir = tempDirPath.toFile();
        tempDir.deleteOnExit();

        // matching files
        File f1 = new File(tempDir, "log-2021-01-01.txt");
        File f2 = new File(tempDir, "log-2021-12-31.txt");
        // non‑matching files
        File f3 = new File(tempDir, "readme.md");
        File f4 = new File(tempDir, "log-2021-01-01.log"); // wrong extension
        // create them on disk
        assertTrue(f1.createNewFile());
        assertTrue(f2.createNewFile());
        assertTrue(f3.createNewFile());
        assertTrue(f4.createNewFile());

        // 2. Define the regex that should match only the two .txt log files.
        String regex = "log-\\d{4}-\\d{2}-\\d{2}\\.txt";

        // 3. Invoke the method under test.
        File[] matched = FileFilterUtil.filesInFolderMatchingStemRegex(tempDir, regex);

        // 4. Verify that only the expected files are returned.
        assertNotNull(matched);
        assertEquals(2, matched.length);
        Set<String> names = new HashSet<>();
        for (File f : matched) {
            names.add(f.getName());
        }
        assertThat(names, Matchers.containsInAnyOrder(f1.getName(), f2.getName()));

        // 5. Edge case: null folder should yield an empty array.
        File[] nullResult = FileFilterUtil.filesInFolderMatchingStemRegex(null, regex);
        assertNotNull(nullResult);
        assertEquals(0, nullResult.length);

        // 6. Edge case: a regular file (not a directory) should also yield an empty array.
        Path regularFilePath = Files.createTempFile("regular", ".txt");
        File regularFile = regularFilePath.toFile();
        regularFile.deleteOnExit();
        File[] nonDirResult = FileFilterUtil.filesInFolderMatchingStemRegex(regularFile, regex);
        assertNotNull(nonDirResult);
        assertEquals(0, nonDirResult.length);
    }
}
