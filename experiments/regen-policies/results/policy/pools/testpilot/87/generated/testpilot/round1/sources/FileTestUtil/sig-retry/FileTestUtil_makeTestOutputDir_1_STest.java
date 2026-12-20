package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileTestUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;

/**
 * Tests for {@link FileTestUtil#makeTestOutputDir()}.
 */
public class FileTestUtil_makeTestOutputDir_1_STest {

    /**
     * Verifies that {@code makeTestOutputDir()} creates the expected
     * {@code target/test-output} directory, that the directory is indeed a
     * directory, and that the method can be called repeatedly without throwing
     * an exception or altering the result.
     */
    @Test
    public void testMakeTestOutputDir() {
        // The parent {@code target} directory must exist because the utility
        // method throws an IllegalStateException otherwise.
        File targetDir = new File("target");
        if (!targetDir.isDirectory()) {
            //noinspection ResultOfMethodCallIgnored
            targetDir.mkdirs();
        }
        assertTrue("Pre‑condition: target directory must exist", targetDir.isDirectory());

        // The directory that the utility method is expected to create.
        File testOutputDir = new File(targetDir, "test-output");

        // Ensure a clean start: delete the directory if it already exists.
        if (testOutputDir.exists()) {
            deleteRecursively(testOutputDir);
        }
        assertFalse("Pre‑condition: test output directory must not exist", testOutputDir.exists());

        // First invocation – should create the directory.
        FileTestUtil.makeTestOutputDir();

        // Verify that the directory now exists and is a directory.
        assertTrue("Directory should have been created", testOutputDir.exists());
        assertTrue("Created path must be a directory", testOutputDir.isDirectory());

        // Second invocation – should be idempotent and leave the directory intact.
        FileTestUtil.makeTestOutputDir();

        // Verify again that the directory still exists.
        assertTrue("Directory must still exist after a second call", testOutputDir.exists());
        assertTrue("Directory must still be a directory after a second call", testOutputDir.isDirectory());
    }

    /**
     * Recursively deletes a file or directory.
     *
     * @param file the file or directory to delete
     */
    private static void deleteRecursively(File file) {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        //noinspection ResultOfMethodCallIgnored
        file.delete();
    }
}
