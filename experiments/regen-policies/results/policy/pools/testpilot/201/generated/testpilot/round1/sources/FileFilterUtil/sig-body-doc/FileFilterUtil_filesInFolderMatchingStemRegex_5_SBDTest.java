package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileFilterUtil#filesInFolderMatchingStemRegex(File, String)}.
 */
public class FileFilterUtil_filesInFolderMatchingStemRegex_5_SBDTest {

    @Test
    public void testFilesInFolderMatchingStemRegex() throws IOException {
        // 1. Null file should yield an empty array
        File[] nullResult = FileFilterUtil.filesInFolderMatchingStemRegex(null, ".*");
        assertNotNull(nullResult);
        assertEquals(0, nullResult.length);

        // 2. Non‑directory file should also yield an empty array
        File tempFile = File.createTempFile("notADir", ".txt");
        try {
            File[] nonDirResult = FileFilterUtil.filesInFolderMatchingStemRegex(tempFile, ".*");
            assertNotNull(nonDirResult);
            assertEquals(0, nonDirResult.length);
        } finally {
            tempFile.delete();
        }

        // 3. Create a temporary directory with a mixture of files
        Path tempDirPath = Files.createTempDirectory("testDir");
        File tempDir = tempDirPath.toFile();
        try {
            // files that should match
            File f1 = new File(tempDir, "app.log");
            File f2 = new File(tempDir, "app.log.1");
            File f3 = new File(tempDir, "app.log.2");
            // file that should NOT match
            File f4 = new File(tempDir, "readme.txt");

            assertTrue(f1.createNewFile());
            assertTrue(f2.createNewFile());
            assertTrue(f3.createNewFile());
            assertTrue(f4.createNewFile());

            // Regex that matches "app.log" and "app.log.<digits>"
            String stemRegex = "app\\.log(\\.\\d+)?";

            File[] matched = FileFilterUtil.filesInFolderMatchingStemRegex(tempDir, stemRegex);
            assertNotNull(matched);
            // Expect exactly three matching files
            assertThat(matched.length, is(3));

            // Verify that the returned files are exactly the expected ones (order not guaranteed)
            assertThat(
                matched,
                arrayContainingInAnyOrder(
                    equalTo(f1),
                    equalTo(f2),
                    equalTo(f3)
                )
            );

            // Ensure the non‑matching file is not present
            for (File file : matched) {
                assertNotEquals("readme.txt", file.getName());
            }
        } finally {
            // Cleanup: delete all files and the temporary directory
            for (File child : tempDir.listFiles()) {
                child.delete();
            }
            tempDir.delete();
        }
    }
}
