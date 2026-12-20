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
     * {@code target/test-output} directory when it does not already exist.
     */
    @Test
    public void testMakeTestOutputDir() {
        // Ensure the Maven “target” directory exists – the utility method expects it.
        File targetDir = new File("target");
        if (!targetDir.isDirectory()) {
            assertTrue("Failed to create target directory", targetDir.mkdirs());
        }

        // The directory that the utility method is supposed to create.
        File testOutputDir = new File(targetDir, "test-output");

        // Ensure a clean start: delete the directory if it already exists.
        if (testOutputDir.exists()) {
            deleteRecursively(testOutputDir);
        }
        assertFalse("Pre‑condition: test output directory must not exist", testOutputDir.exists());

        // Invoke the method under test.
        FileTestUtil.makeTestOutputDir();

        // The method should have created the directory.
        assertTrue("makeTestOutputDir() should create the test output directory",
                testOutputDir.isDirectory());

        // Clean up after ourselves so the test is repeatable.
        deleteRecursively(testOutputDir);
        assertFalse("Post‑condition: test output directory should be removed", testOutputDir.exists());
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
        // Ignore the boolean result; if deletion fails the test will fail later.
        file.delete();
    }
}
