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
import java.util.List;
import java.util.stream.Collectors;

public class FileFilterUtil_filesInFolderMatchingStemRegex_5_SBDTest {

    @Test
    public void testFilesInFolderMatchingStemRegex() throws IOException {
        // ----- Setup a temporary directory with a mix of files -----
        Path tempDir = Files.createTempDirectory("ffutil-test-");
        File dir = tempDir.toFile();

        // files that should match the regex
        File f1 = new File(dir, "app.log");
        File f2 = new File(dir, "app.log.1");
        File f3 = new File(dir, "app.log.2");
        // file that should NOT match
        File f4 = new File(dir, "readme.txt");
        // create them on disk
        assertTrue(f1.createNewFile());
        assertTrue(f2.createNewFile());
        assertTrue(f3.createNewFile());
        assertTrue(f4.createNewFile());

        // ----- 1. Normal usage: matching regex -----
        String regex = "app\\.log(\\.\\d+)?"; // matches app.log, app.log.1, app.log.2
        File[] matched = FileFilterUtil.filesInFolderMatchingStemRegex(dir, regex);
        assertNotNull("Result should never be null", matched);
        assertEquals("Should find exactly three matching files", 3, matched.length);

        List<String> matchedNames = Arrays.stream(matched)
                                          .map(File::getName)
                                          .collect(Collectors.toList());
        assertThat("Returned file names must match expected set (any order)",
                matchedNames,
                Matchers.containsInAnyOrder("app.log", "app.log.1", "app.log.2"));

        // ----- 2. Null directory argument -----
        File[] nullResult = FileFilterUtil.filesInFolderMatchingStemRegex(null, ".*");
        assertNotNull("Null input should yield empty array, not null", nullResult);
        assertEquals("Null input must return empty array", 0, nullResult.length);

        // ----- 3. Argument that is not a directory (regular file) -----
        File regularFile = new File(dir, "regular.txt");
        assertTrue("Create a regular file for non‑directory test", regularFile.createNewFile());
        File[] nonDirResult = FileFilterUtil.filesInFolderMatchingStemRegex(regularFile, ".*");
        assertNotNull("Non‑directory input should yield empty array, not null", nonDirResult);
        assertEquals("Non‑directory input must return empty array", 0, nonDirResult.length);

        // Cleanup temporary files (best‑effort, JUnit will delete the temp folder on VM exit)
        f1.delete();
        f2.delete();
        f3.delete();
        f4.delete();
        regularFile.delete();
        dir.delete();
    }
}
