package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileTestUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/**
 * Tests for {@link FileTestUtil#makeTestOutputDir()}.
 *
 * The test verifies that the method creates the directory defined by
 * {@code CoreTestConstants.OUTPUT_DIR_PREFIX} when the target directory
 * ( {@code CoreTestConstants.TARGET_DIR} ) exists.
 *
 * This version creates the target directory if it is missing, so the test
 * can run in any environment (e.g. IDE, CI, or a fresh checkout).
 */
public class FileTestUtil_makeTestOutputDir_1_SBTest {

    @Test
    public void testMakeTestOutputDir() throws IOException {
        // Resolve the directories used by the utility method.
        File targetDir = new File(CoreTestConstants.TARGET_DIR);
        File outputDir = new File(CoreTestConstants.OUTPUT_DIR_PREFIX);

        // Ensure the target directory exists – create it if necessary.
        if (!targetDir.exists()) {
            Files.createDirectories(targetDir.toPath());
        }
        assertTrue("Target directory must exist for the test to be meaningful",
                targetDir.isDirectory());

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

        // Optionally clean up the target directory if we created it for the test.
        // We only delete it if it was empty before the test started.
        if (targetDir.listFiles() != null && targetDir.listFiles().length == 0) {
            Files.deleteIfExists(targetDir.toPath());
        }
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
