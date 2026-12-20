package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileTestUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;

/**
 * Tests for {@link FileTestUtil#makeTestOutputDir()}.
 *
 * The test verifies that the method creates the directory defined by
 * {@code CoreTestConstants.OUTPUT_DIR_PREFIX} when the target directory
 * ( {@code CoreTestConstants.TARGET_DIR} ) exists.
 */
public class FileTestUtil_makeTestOutputDir_1_SBTest {

    @Test
    public void testMakeTestOutputDir() throws IOException {
        // Resolve the directories used by the utility method.
        File targetDir = new File(CoreTestConstants.TARGET_DIR);
        File outputDir = new File(CoreTestConstants.OUTPUT_DIR_PREFIX);

        // The test can only succeed if the target directory exists – this is true
        // for a normal Logback build (the "target" folder). Guard against a broken
        // environment with a clear assertion.
        assertTrue("Target directory must exist for the test to be meaningful",
                targetDir.exists() && targetDir.isDirectory());

        // Ensure a clean start: delete the output directory if it already exists.
        if (outputDir.exists()) {
            deleteRecursively(outputDir);
        }
        assertFalse("Output directory should not exist before the call", outputDir.exists());

        // Exercise the method under test.
        FileTestUtil.makeTestOutputDir();

        // Verify that the directory has been created.
        assertTrue("Output directory should have been created", outputDir.exists());
        assertTrue("Output directory should be a directory", outputDir.isDirectory());

        // Clean up after ourselves so the test does not leave artefacts.
        deleteRecursively(outputDir);
        assertFalse("Output directory should be removed after cleanup", outputDir.exists());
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
