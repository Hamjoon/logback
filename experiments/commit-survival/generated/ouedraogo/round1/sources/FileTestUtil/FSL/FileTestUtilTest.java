package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileTestUtil;
import ch.qos.logback.core.testUtil.CoreTestConstants;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class FileTestUtilTest {

    private File originalTargetDir;
    private File originalOutputDir;
    private String originalTargetDirPath;
    private String originalOutputDirPath;

    /**
     * Save the original values of the constants and create a clean temporary
     * directory structure that will be used by the tests.
     */
    @Before
    public void setUp() throws Exception {
        // Remember original constant values so we can restore them later
        Field targetField = CoreTestConstants.class.getDeclaredField("TARGET_DIR");
        targetField.setAccessible(true);
        originalTargetDirPath = (String) targetField.get(null);

        Field outputField = CoreTestConstants.class.getDeclaredField("OUTPUT_DIR_PREFIX");
        outputField.setAccessible(true);
        originalOutputDirPath = (String) outputField.get(null);

        // Create a temporary root directory that will act as the "target" directory
        originalTargetDir = new File(System.getProperty("java.io.tmpdir"),
                "FileTestUtilTest_target_" + System.nanoTime());
        assertTrue("Unable to create temporary target directory", originalTargetDir.mkdirs());

        // The output directory is a child of the target directory
        originalOutputDir = new File(originalTargetDir, "test-output");

        // Point the constants to the temporary locations
        targetField.set(null, originalTargetDir.getAbsolutePath());
        outputField.set(null, originalOutputDir.getAbsolutePath());
    }

    /**
     * Restore the original constant values and delete any temporary files that
     * were created during the test run.
     */
    @After
    public void tearDown() throws Exception {
        // Restore original constants
        Field targetField = CoreTestConstants.class.getDeclaredField("TARGET_DIR");
        targetField.setAccessible(true);
        targetField.set(null, originalTargetDirPath);

        Field outputField = CoreTestConstants.class.getDeclaredField("OUTPUT_DIR_PREFIX");
        outputField.setAccessible(true);
        outputField.set(null, originalOutputDirPath);

        // Clean up the temporary directories/files
        deleteRecursively(originalTargetDir);
    }

    private void deleteRecursively(File f) {
        if (f == null || !f.exists()) {
            return;
        }
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        f.delete();
    }

    /**
     * Normal case – target directory exists and output directory does not.
     * After invoking the method the output directory must exist.
     */
    @Test
    public void testMakeTestOutputDirCreatesDirectoryWhenMissing() {
        assertTrue("Target directory must exist before test", originalTargetDir.isDirectory());
        assertFalse("Output directory must NOT exist before test", originalOutputDir.exists());

        // Call the method under test
        FileTestUtil.makeTestOutputDir();

        // Verify that the output directory has been created
        assertTrue("Output directory should have been created", originalOutputDir.isDirectory());
    }

    /**
     * If the output directory already exists the method should simply return
     * without throwing any exception.
     */
    @Test
    public void testMakeTestOutputDirWhenOutputAlreadyExists() {
        // Pre‑create the output directory
        assertTrue("Failed to create output dir for setup", originalOutputDir.mkdirs());
        assertTrue("Output directory must exist before test", originalOutputDir.isDirectory());

        // No exception should be thrown
        FileTestUtil.makeTestOutputDir();

        // The directory must still exist
        assertTrue("Output directory must still exist after call", originalOutputDir.isDirectory());
    }

    /**
     * When the target directory does not exist the method must throw an
     * IllegalStateException with a message that contains the missing path.
     */
    @Test
    public void testMakeTestOutputDirFailsWhenTargetMissing() throws Exception {
        // Delete the temporary target directory to simulate a missing target
        deleteRecursively(originalTargetDir);
        assertFalse("Target directory must be missing for this test", originalTargetDir.exists());

        try {
            FileTestUtil.makeTestOutputDir();
            fail("Expected IllegalStateException because target directory does not exist");
        } catch (IllegalStateException e) {
            assertTrue("Exception message should contain the missing target path",
                    e.getMessage().contains(originalTargetDir.getAbsolutePath()));
        }
    }

    /**
     * If {@code mkdir()} returns {@code false} (e.g. because a file with the same
     * name already exists) the method must throw an IllegalStateException.
     */
    @Test
    public void testMakeTestOutputDirFailsWhenMkdirReturnsFalse() throws Exception {
        // Ensure the target directory exists
        assertTrue("Target directory must exist for this test", originalTargetDir.isDirectory());

        // Create a regular file where the output directory should be.
        // This will cause mkdir() to fail because a file already occupies the path.
        File bogusFile = new File(originalOutputDir.getAbsolutePath());
        assertTrue("Failed to create a regular file that collides with output dir",
                bogusFile.createNewFile());

        try {
            FileTestUtil.makeTestOutputDir();
            fail("Expected IllegalStateException because mkdir() should fail");
        } catch (IllegalStateException e) {
            assertTrue("Exception message should start with \"Failed to create\"",
                    e.getMessage().startsWith("Failed to create"));
        }
    }
}
