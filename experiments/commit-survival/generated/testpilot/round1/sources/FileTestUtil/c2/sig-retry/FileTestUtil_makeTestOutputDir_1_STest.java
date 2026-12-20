package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileTestUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;

/**
 * Tests for {@link FileTestUtil#makeTestOutputDir()}.
 */
public class FileTestUtil_makeTestOutputDir_1_STest {

    @Test
    public void testMakeTestOutputDir() throws IOException {
        // The parent directory that the utility expects to exist.
        File targetDir = new File("target");
        if (!targetDir.exists()) {
            // Ensure the required parent directory exists before invoking the method.
            assertTrue("Failed to create target directory", targetDir.mkdirs());
        }
        assertTrue("Pre‑condition: target directory must exist", targetDir.isDirectory());

        // The directory that makeTestOutputDir() is expected to create.
        File testOutputDir = new File(targetDir, "test-output");

        // Ensure a clean state: delete the directory if it already exists.
        if (testOutputDir.exists()) {
            deleteRecursively(testOutputDir);
        }
        assertFalse("Pre‑condition: test output directory must not exist", testOutputDir.exists());

        // Invoke the method under test.
        FileTestUtil.makeTestOutputDir();

        // Verify that the directory now exists and is a writable directory.
        assertTrue("The test output directory should have been created", testOutputDir.exists());
        assertTrue("The test output directory should be a directory", testOutputDir.isDirectory());
        assertTrue("The test output directory should be writable", testOutputDir.canWrite());
    }

    /**
     * Recursively deletes a file or directory.
     *
     * @param file the file or directory to delete
     * @throws IOException if deletion fails
     */
    private static void deleteRecursively(File file) throws IOException {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        if (!file.delete()) {
            throw new IOException("Failed to delete " + file.getAbsolutePath());
        }
    }
}
