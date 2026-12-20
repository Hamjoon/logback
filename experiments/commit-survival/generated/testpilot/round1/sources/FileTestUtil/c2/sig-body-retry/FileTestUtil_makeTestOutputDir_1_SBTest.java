package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.util.FileTestUtil;
import org.junit.Test;

import java.io.File;

import static org.junit.Assert.*;

public class FileTestUtil_makeTestOutputDir_1_SBTest {

    // Replicate the constants that were originally provided by CoreTestConstants
    private static final String TARGET_DIR = "target";
    private static final String OUTPUT_DIR_PREFIX = TARGET_DIR + File.separator + "test-output";

    @Test
    public void testMakeTestOutputDir() {
        // Resolve the directories used by the utility
        File targetDir = new File(TARGET_DIR);
        File outputDir = new File(OUTPUT_DIR_PREFIX);

        // Ensure a clean state: delete the output directory if it already exists
        if (outputDir.exists()) {
            assertTrue("Pre‑test cleanup failed", deleteRecursively(outputDir));
        }

        // Make sure the target directory exists – the method under test requires it
        // targetDir.mkdirs() returns false if the directory already exists, so we also accept isDirectory()
        assertTrue("Unable to create target directory for the test",
                targetDir.mkdirs() || targetDir.isDirectory());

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
