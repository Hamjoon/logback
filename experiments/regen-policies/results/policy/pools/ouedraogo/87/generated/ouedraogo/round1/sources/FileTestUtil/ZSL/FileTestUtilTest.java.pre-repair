package ch.qos.logback.core.testUtil;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FileTestUtilTest {

    // -------------------------------------------------------------------------
    // Helper fields pointing to the constants used by the class under test
    // -------------------------------------------------------------------------
    private final String targetDirPath = CoreTestConstants.TARGET_DIR;
    private final String outputDirPath = CoreTestConstants.OUTPUT_DIR_PREFIX;

    private File targetDir;
    private File outputDir;

    // -------------------------------------------------------------------------
    // Test lifecycle management
    // -------------------------------------------------------------------------
    @Before
    public void setUp() throws IOException {
        // Ensure a clean environment before each test
        targetDir = new File(targetDirPath);
        outputDir = new File(outputDirPath);

        // Remove any leftovers from previous runs
        deleteRecursively(outputDir);
        deleteRecursively(targetDir);

        // Re‑create the target directory – the method under test expects it to exist
        assertTrue("Unable to create target directory", targetDir.mkdirs());
    }

    @After
    public void tearDown() {
        // Clean everything we created during the test run
        deleteRecursively(outputDir);
        deleteRecursively(targetDir);
    }

    // -------------------------------------------------------------------------
    // Test cases
    // -------------------------------------------------------------------------

    /**
     * When the {@code target} directory exists and is a directory and the
     * {@code testoutput} directory does not exist, {@code makeTestOutputDir()}
     * must create the {@code testoutput} directory.
     */
    @Test
    public void testMakeTestOutputDirCreatesDirectory() {
        // pre‑condition: output directory must not exist
        assertFalse("Output directory should not exist before the call", outputDir.exists());

        // invoke the method under test
        FileTestUtil.makeTestOutputDir();

        // post‑condition: output directory must now exist and be a directory
        assertTrue("Output directory should have been created", outputDir.exists());
        assertTrue("Output directory should be a directory", outputDir.isDirectory());
    }

    /**
     * If the {@code testoutput} directory already exists, the method must
     * succeed silently (i.e. must not throw an exception).
     */
    @Test
    public void testMakeTestOutputDirWhenOutputAlreadyExists() throws IOException {
        // Create the output directory beforehand
        assertTrue("Unable to pre‑create output directory", outputDir.mkdirs());

        // The method should simply return without error
        FileTestUtil.makeTestOutputDir();

        // Verify that the directory is still there
        assertTrue("Output directory must still exist after the call", outputDir.exists());
        assertTrue("Output directory must still be a directory", outputDir.isDirectory());
    }

    /**
     * If the {@code target} directory does not exist, the method must throw an
     * {@link IllegalStateException}.
     */
    @Test
    public void testMakeTestOutputDirThrowsWhenTargetMissing() {
        // Remove the target directory to simulate the error condition
        deleteRecursively(targetDir);
        assertFalse("Target directory must be removed for this test", targetDir.exists());

        try {
            FileTestUtil.makeTestOutputDir();
            fail("Expected IllegalStateException because target directory is missing");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString(CoreTestConstants.TARGET_DIR));
        }
    }

    /**
     * If the {@code target} path exists but is a regular file (not a directory),
     * the method must also throw an {@link IllegalStateException}.
     */
    @Test
    public void testMakeTestOutputDirThrowsWhenTargetIsFile() throws IOException {
        // Replace the target directory with a regular file
        deleteRecursively(targetDir);
        assertTrue("Unable to create a regular file at target location", targetDir.createNewFile());
        assertTrue("Target path must be a file now", targetDir.isFile());

        try {
            FileTestUtil.makeTestOutputDir();
            fail("Expected IllegalStateException because target is a file, not a directory");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString(CoreTestConstants.TARGET_DIR));
        }
    }

    // -------------------------------------------------------------------------
    // Utility methods
    // -------------------------------------------------------------------------

    /**
     * Recursively deletes a file or directory tree.  If the path does not exist,
     * the method does nothing.
     *
     * @param file the file or directory to delete
     */
    private void deleteRecursively(File file) {
        if (file == null || !file.exists()) {
            return;
        }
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
