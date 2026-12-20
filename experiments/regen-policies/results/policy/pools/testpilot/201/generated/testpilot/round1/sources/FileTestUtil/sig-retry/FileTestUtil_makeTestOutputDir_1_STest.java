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
     * Verifies that {@code makeTestOutputDir()} creates the expected test‑output directory.
     */
    @Test
    public void testMakeTestOutputDir() {
        // The directory that Logback's test utilities use for output.
        File targetDir = new File("target");
        File testOutputDir = new File(targetDir, "test-output");

        // Ensure the parent 'target' directory exists – makeTestOutputDir assumes it.
        if (!targetDir.exists()) {
            //noinspection ResultOfMethodCallIgnored
            targetDir.mkdirs();
        }
        assertTrue("Pre‑condition: target directory must exist", targetDir.isDirectory());

        // Ensure a clean state: delete the test‑output directory if it already exists.
        if (testOutputDir.exists()) {
            deleteRecursively(testOutputDir);
        }
        assertFalse("Pre‑condition: test output directory must not exist", testOutputDir.exists());

        // Invoke the method under test.
        FileTestUtil.makeTestOutputDir();

        // The method should have created the directory.
        assertTrue("The test output directory should have been created", testOutputDir.exists());
        assertTrue("The test output directory should be a directory", testOutputDir.isDirectory());

        // Clean up after ourselves so the test does not leave artefacts.
        deleteRecursively(testOutputDir);
    }

    /**
     * Recursively deletes a file or directory.
     *
     * @param f the file or directory to delete
     */
    private static void deleteRecursively(File f) {
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        //noinspection ResultOfMethodCallIgnored
        f.delete();
    }
}
