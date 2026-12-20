package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileFilterUtil_isEmptyDirectory_4_SBTest {

    @Test
    public void testIsEmptyDirectory() throws IOException {
        // 1. Create a temporary empty directory and verify it is reported as empty.
        Path emptyDirPath = Files.createTempDirectory("emptyDir");
        File emptyDir = emptyDirPath.toFile();
        try {
            assertTrue("Empty directory should be reported as empty",
                    FileFilterUtil.isEmptyDirectory(emptyDir));
        } finally {
            // Cleanup the empty directory
            emptyDir.delete();
        }

        // 2. Create a temporary directory with a file inside and verify it is reported as non‑empty.
        Path nonEmptyDirPath = Files.createTempDirectory("nonEmptyDir");
        File nonEmptyDir = nonEmptyDirPath.toFile();
        // create a file inside the directory
        File innerFile = new File(nonEmptyDir, "inner.txt");
        assertTrue("Failed to create inner file", innerFile.createNewFile());
        try {
            assertFalse("Directory containing a file should not be reported as empty",
                    FileFilterUtil.isEmptyDirectory(nonEmptyDir));
        } finally {
            // Cleanup: delete file then directory
            innerFile.delete();
            nonEmptyDir.delete();
        }

        // 3. Pass a regular file (not a directory) and verify IllegalArgumentException is thrown.
        Path regularFilePath = Files.createTempFile("regularFile", ".tmp");
        File regularFile = regularFilePath.toFile();
        try {
            try {
                FileFilterUtil.isEmptyDirectory(regularFile);
                fail("Expected IllegalArgumentException when passing a non‑directory file");
            } catch (IllegalArgumentException e) {
                // expected exception
                assertTrue(e.getMessage().contains("must be a directory"));
            }
        } finally {
            // Cleanup the regular file
            regularFile.delete();
        }
    }
}
