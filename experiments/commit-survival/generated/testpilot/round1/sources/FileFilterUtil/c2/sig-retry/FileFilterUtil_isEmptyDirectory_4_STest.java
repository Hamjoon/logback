package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileFilterUtil#isEmptyDirectory(File)}.
 */
public class FileFilterUtil_isEmptyDirectory_4_STest {

    @Test
    public void testIsEmptyDirectory() throws IOException {
        // 1. Empty temporary directory → should be reported as empty.
        Path emptyDirPath = Files.createTempDirectory("emptyDir");
        File emptyDir = emptyDirPath.toFile();
        try {
            assertTrue("Empty directory should be reported as empty",
                    FileFilterUtil.isEmptyDirectory(emptyDir));
        } finally {
            // Cleanup the empty directory (it is still empty).
            emptyDir.delete();
        }

        // 2. Directory containing a file → should NOT be reported as empty.
        Path nonEmptyDirPath = Files.createTempDirectory("nonEmptyDir");
        File nonEmptyDir = nonEmptyDirPath.toFile();
        try {
            // Create a regular file inside the directory.
            Path innerFile = Files.createTempFile(nonEmptyDirPath, "inner", ".txt");
            File inner = innerFile.toFile();
            assertTrue("Inner file should exist", inner.isFile());

            assertFalse("Directory containing a file should not be reported as empty",
                    FileFilterUtil.isEmptyDirectory(nonEmptyDir));
        } finally {
            // Delete the inner file and the directory.
            for (File f : nonEmptyDir.listFiles()) {
                f.delete();
            }
            nonEmptyDir.delete();
        }

        // 3. Regular file (not a directory) → should throw IllegalArgumentException.
        Path regularFilePath = Files.createTempFile("regular", ".txt");
        File regularFile = regularFilePath.toFile();
        try {
            try {
                FileFilterUtil.isEmptyDirectory(regularFile);
                fail("Expected IllegalArgumentException for a regular file");
            } catch (IllegalArgumentException expected) {
                // expected behaviour
            }
        } finally {
            regularFile.delete();
        }

        // 4. Non‑existent path → should throw IllegalArgumentException.
        File nonExistent = new File("nonexistent_dir_12345");
        try {
            FileFilterUtil.isEmptyDirectory(nonExistent);
            fail("Expected IllegalArgumentException for a non‑existent path");
        } catch (IllegalArgumentException expected) {
            // expected behaviour
        }
    }
}
