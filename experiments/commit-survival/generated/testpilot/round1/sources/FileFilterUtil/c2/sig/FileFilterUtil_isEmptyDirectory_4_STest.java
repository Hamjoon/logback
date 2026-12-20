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
        // 1. Create an empty temporary directory and verify that it is reported as empty.
        Path emptyDirPath = Files.createTempDirectory("emptyDir");
        File emptyDir = emptyDirPath.toFile();
        try {
            assertTrue("Empty directory should be reported as empty",
                    FileFilterUtil.isEmptyDirectory(emptyDir));
        } finally {
            // Cleanup the empty directory (it is still empty).
            emptyDir.delete();
        }

        // 2. Create a temporary directory, add a file inside, and verify that it is NOT reported as empty.
        Path nonEmptyDirPath = Files.createTempDirectory("nonEmptyDir");
        File nonEmptyDir = nonEmptyDirPath.toFile();
        try {
            // Create a regular file inside the directory.
            Path innerFile = Files.createTempFile(nonEmptyDirPath, "inner", ".txt");
            File inner = innerFile.toFile();
            // Ensure the file really exists.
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

        // 3. Pass a regular file (not a directory) and verify that the method returns false.
        Path regularFilePath = Files.createTempFile("regular", ".txt");
        File regularFile = regularFilePath.toFile();
        try {
            assertFalse("A regular file should not be considered an empty directory",
                    FileFilterUtil.isEmptyDirectory(regularFile));
        } finally {
            regularFile.delete();
        }

        // 4. Pass a non‑existent file reference and verify that the method returns false.
        File nonExistent = new File("nonexistent_dir_12345");
        assertFalse("Non‑existent path should not be considered an empty directory",
                FileFilterUtil.isEmptyDirectory(nonExistent));
    }
}
