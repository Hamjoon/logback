package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.CoreTestConstants;
import org.junit.Test;

import java.io.File;

import static org.junit.Assert.*;

public class FileTestUtil_makeTestOutputDir_1_SBTest {

    @Test
    public void testMakeTestOutputDir() {
        // Resolve the directories used by the utility
        File targetDir = new File(CoreTestConstants.TARGET_DIR);
        File outputDir = new File(CoreTestConstants.OUTPUT_DIR_PREFIX);

        // Ensure a clean state: delete the output directory if it already exists
        if (outputDir.exists()) {
            assertTrue("Pre‑test cleanup failed", deleteRecursively(outputDir));
        }

        // Make sure the target directory exists – the method under test requires it
        assertTrue("Unable to create target directory for the test", targetDir.mkdirs());

        // Call the method under test
        FileTestUtil.makeTestOutputDir();

        // Verify that the output directory has been created
        assertTrue("Output directory was not created", outputDir.exists());
        assertTrue("Output path is not a directory", outputDir.isDirectory());

        // Clean up after ourselves
        assertTrue("Post‑test cleanup failed", deleteRecursively(outputDir));
    }

    /**
     * Recursively delete a file or directory.
     *
     * @param file the file or directory to delete
     * @return {@code true} if the file was successfully deleted, {@code false} otherwise
     */
    private static boolean deleteRecursively(File file) {
        if (file.isDirectory()) {
            File[] children = file.listFiles();
            if (children != null) {
                for (File child : children) {
                    if (!deleteRecursively(child)) {
                        return false;
                    }
                }
            }
        }
        return file.delete();
    }
}
