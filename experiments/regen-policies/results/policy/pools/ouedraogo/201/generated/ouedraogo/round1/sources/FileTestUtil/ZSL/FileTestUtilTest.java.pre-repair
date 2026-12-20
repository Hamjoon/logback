package ch.qos.logback.core.testUtil;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

public class FileTestUtilTest {

    // These constants are defined in CoreTestConstants. We repeat the expected values here
    // so the test can create the required directory structure without accessing the original class.
    // If the actual library changes the values, adjust them accordingly.
    private static final String TARGET_DIR = CoreTestConstants.TARGET_DIR;          // e.g. "target"
    private static final String OUTPUT_DIR_PREFIX = CoreTestConstants.OUTPUT_DIR_PREFIX; // e.g. "test-output"

    private File targetDir;
    private File outputDir;

    /**
     * Creates a clean environment before each test.
     * <p>
     * - Ensures the target directory exists and is a directory.
     * - Ensures the output directory does not exist (or is removed) unless a test explicitly creates it.
     */
    @Before
    public void setUp() throws IOException {
        targetDir = new File(TARGET_DIR);
        outputDir = new File(OUTPUT_DIR_PREFIX);

        // make sure the target directory exists and is a directory
        if (!targetDir.exists()) {
            assertTrue("Failed to create target directory " + targetDir, targetDir.mkdirs());
        } else {
            assertTrue("Target must be a directory", targetDir.isDirectory());
        }

        // delete the output directory if it exists (could be a leftover from a previous run)
        if (outputDir.exists()) {
            deleteRecursively(outputDir);
        }
        assertFalse("Output directory must not exist before a test starts", outputDir.exists());
    }

    /**
     * Cleans up any files/directories that were created during a test.
     */
    @After
    public void tearDown() {
        // clean output directory (if it was created)
        if (outputDir.exists()) {
            deleteRecursively(outputDir);
        }
        // we do NOT delete the target directory because other tests in the suite may rely on it.
    }

    /**
     * Helper that deletes a file or directory recursively.
     */
    private void deleteRecursively(File f) {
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

    /**
     * Scenario 1 – normal flow.
     * <p>
     * The target directory exists, the output directory does not exist.
     * The method must create the output directory.
     */
    @Test
    public void testMakeTestOutputDirCreatesDirectory() {
        // pre‑condition verified by setUp()
        assertTrue("Target directory must exist", targetDir.exists() && targetDir.isDirectory());
        assertFalse("Output directory must not exist before invocation", outputDir.exists());

        // invoke the method under test
        FileTestUtil.makeTestOutputDir();

        // post‑condition: output directory now exists and is a directory
        assertTrue("Output directory should have been created", outputDir.exists());
        assertTrue("Output directory should be a directory", outputDir.isDirectory());
    }

    /**
     * Scenario 2 – idempotent call.
     * <p>
     * When the output directory already exists, the method should simply return
     * without throwing an exception.
     */
    @Test
    public void testMakeTestOutputDirWhenAlreadyExists() throws IOException {
        // create the output directory manually
        assertTrue("Failed to create output directory manually", outputDir.mkdir());

        // sanity check
        assertTrue(outputDir.exists());
        assertTrue(outputDir.isDirectory());

        // second call must not fail
        FileTestUtil.makeTestOutputDir();

        // directory must still exist
        assertTrue(outputDir.exists());
        assertTrue(outputDir.isDirectory());
    }

    /**
     * Scenario 3 – target directory does not exist.
     * <p>
     * The method must throw IllegalStateException with a message that contains the
     * name of the missing target directory.
     */
    @Test
    public void testMakeTestOutputDirFailsWhenTargetMissing() {
        // Remove the target directory for this test
        assertTrue("Failed to delete target directory", deleteDirectory(targetDir));
        assertFalse("Target directory should be gone", targetDir.exists());

        try {
            FileTestUtil.makeTestOutputDir();
            fail("Expected IllegalStateException because target directory is missing");
        } catch (IllegalStateException ise) {
            // verify that the exception message mentions the target directory name
            assertTrue("Exception message should contain target dir name",
                    ise.getMessage().contains(CoreTestConstants.TARGET_DIR));
        } finally {
            // restore target directory for subsequent tests
            assertTrue("Failed to recreate target directory", targetDir.mkdirs());
        }
    }

    /**
     * Scenario 4 – target exists but is a regular file, not a directory.
     * <p>
     * The method should treat this as an invalid target and throw IllegalStateException.
     */
    @Test
    public void testMakeTestOutputDirFailsWhenTargetIsFile() throws IOException {
        // Replace the target directory with a regular file
        assertTrue("Failed to delete existing target directory", deleteDirectory(targetDir));
        assertTrue("Failed to create a file with target name", targetDir.createNewFile());
        assertTrue("Target must be a file now", targetDir.isFile());

        try {
            FileTestUtil.makeTestOutputDir();
            fail("Expected IllegalStateException because target is not a directory");
        } catch (IllegalStateException ise) {
            assertTrue("Exception message should contain target dir name",
                    ise.getMessage().contains(CoreTestConstants.TARGET_DIR));
        } finally {
            // Clean up the file and recreate a proper directory for other tests
            assertTrue("Failed to delete the file used as target", targetDir.delete());
            assertTrue("Failed to recreate target directory", targetDir.mkdirs());
        }
    }

    /**
     * Utility method that deletes a directory and all of its contents.
     * Returns {@code true} if the directory was successfully deleted.
     */
    private boolean deleteDirectory(File dir) {
        if (!dir.exists()) {
            return true;
        }
        deleteRecursively(dir);
        return !dir.exists();
    }
}
