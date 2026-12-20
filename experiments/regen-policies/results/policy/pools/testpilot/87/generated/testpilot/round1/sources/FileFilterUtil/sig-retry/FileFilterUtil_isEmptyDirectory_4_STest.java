package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileFilterUtil#isEmptyDirectory(File)}.
 *
 * <p>The original test expected the method to return {@code false} for
 * non‑directory arguments, but the actual implementation throws an
 * {@link IllegalArgumentException} when the supplied {@link File} is not a
 * directory. This test has been updated to verify that the exception is
 * thrown for those cases.</p>
 */
public class FileFilterUtil_isEmptyDirectory_4_STest {

    @Test
    public void testIsEmptyDirectory() throws IOException {
        // 1. Empty temporary directory → should be true
        Path emptyDirPath = Files.createTempDirectory("emptyDir");
        File emptyDir = emptyDirPath.toFile();
        try {
            assertTrue("Empty directory should be reported as empty",
                    FileFilterUtil.isEmptyDirectory(emptyDir));

            // 2. Directory containing a file → should be false
            Path innerFile = Files.createFile(emptyDirPath.resolve("inner.txt"));
            assertFalse("Directory with a file should not be reported as empty",
                    FileFilterUtil.isEmptyDirectory(emptyDir));

            // 3. Regular file (not a directory) → should throw IllegalArgumentException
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
                Files.deleteIfExists(regularFilePath);
            }

            // 4. Non‑existent path → should throw IllegalArgumentException
            File nonExistent = new File(emptyDir, "doesNotExist");
            try {
                FileFilterUtil.isEmptyDirectory(nonExistent);
                fail("Expected IllegalArgumentException for a non‑existent path");
            } catch (IllegalArgumentException expected) {
                // expected behaviour
            }
        } finally {
            // Cleanup: delete inner file then the temporary directory
            Files.deleteIfExists(emptyDirPath.resolve("inner.txt"));
            Files.deleteIfExists(emptyDirPath);
        }
    }
}
