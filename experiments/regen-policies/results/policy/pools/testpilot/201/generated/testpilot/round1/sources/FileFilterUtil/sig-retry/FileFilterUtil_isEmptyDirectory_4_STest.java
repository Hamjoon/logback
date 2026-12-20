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
 * The original test expected {@code false} when a regular file was passed,
 * but {@code isEmptyDirectory} throws {@link IllegalArgumentException}
 * for non‑directory arguments. This version asserts that the exception is
 * thrown instead.
 */
public class FileFilterUtil_isEmptyDirectory_4_STest {

    @Test
    public void testIsEmptyDirectory() throws IOException {
        // Create a temporary directory – it should be empty initially.
        Path tempDirPath = Files.createTempDirectory("emptyDirTest");
        File tempDir = tempDirPath.toFile();

        try {
            // Empty directory → true
            assertTrue("Directory should be reported as empty",
                    FileFilterUtil.isEmptyDirectory(tempDir));

            // Add a regular file inside the directory.
            File innerFile = new File(tempDir, "inner.txt");
            Files.write(innerFile.toPath(), "sample".getBytes());

            // Now the directory is not empty → false
            assertFalse("Directory with a file should not be reported as empty",
                    FileFilterUtil.isEmptyDirectory(tempDir));

            // Passing a regular file (not a directory) should throw IllegalArgumentException.
            assertThrows("A regular file should cause IllegalArgumentException",
                    IllegalArgumentException.class,
                    () -> FileFilterUtil.isEmptyDirectory(innerFile));
        } finally {
            // Cleanup: delete the file and directory regardless of test outcome.
            File[] contents = tempDir.listFiles();
            if (contents != null) {
                for (File f : contents) {
                    f.delete();
                }
            }
            tempDir.delete();
        }
    }
}
