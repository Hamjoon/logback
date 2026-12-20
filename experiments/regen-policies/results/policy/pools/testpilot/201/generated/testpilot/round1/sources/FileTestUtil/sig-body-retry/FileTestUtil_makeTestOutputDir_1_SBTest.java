package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileTestUtil;
import ch.qos.logback.core.testUtil.CoreTestConstants;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;

/**
 * Tests for {@link FileTestUtil#makeTestOutputDir()}.
 *
 * The method should create the directory defined by {@link CoreTestConstants#OUTPUT_DIR_PREFIX}
 * when the target directory exists. This test ensures that the directory is created and
 * cleans up after itself.
 */
public class FileTestUtil_makeTestOutputDir_1_SBTest {

    @Test
    public void testMakeTestOutputDir() {
        // Arrange: locate the output directory defined by CoreTestConstants
        File outputDir = new File(CoreTestConstants.OUTPUT_DIR_PREFIX);

        // Ensure the parent (e.g., "target") exists – makeTestOutputDir expects it.
        File parent = outputDir.getParentFile();
        if (parent != null && !parent.exists()) {
            //noinspection ResultOfMethodCallIgnored
            parent.mkdirs();
        }

        // Ensure a clean state: delete the directory if it already exists
        if (outputDir.exists()) {
            deleteRecursively(outputDir);
        }
        assertFalse("Pre‑condition: output directory must not exist before the test", outputDir.exists());

        // Act: invoke the method under test
        FileTestUtil.makeTestOutputDir();

        // Assert: the directory should now exist and be a directory
        assertTrue("Output directory should have been created", outputDir.exists() && outputDir.isDirectory());

        // Clean up: remove the directory created by the test
        deleteRecursively(outputDir);
        assertFalse("Post‑condition: output directory should be removed after cleanup", outputDir.exists());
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
