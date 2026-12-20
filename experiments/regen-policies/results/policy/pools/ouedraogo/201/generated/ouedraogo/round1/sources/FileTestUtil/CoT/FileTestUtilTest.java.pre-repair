package ch.qos.logback.core.testUtil;

// ---------------------------------------------------------------------------
// Imports
// ---------------------------------------------------------------------------
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

// ---------------------------------------------------------------------------
// Test class for {@link FileTestUtil}
// ---------------------------------------------------------------------------
public class FileTestUtilTest {

    // -----------------------------------------------------------------------
    // Helper fields pointing to the directories used by FileTestUtil
    // -----------------------------------------------------------------------
    private final File targetDir = new File(CoreTestConstants.TARGET_DIR);
    private final File outputDir = new File(CoreTestConstants.OUTPUT_DIR_PREFIX);

    // -----------------------------------------------------------------------
    // Set‑up / tear‑down
    // -----------------------------------------------------------------------
    @Before
    public void setUp() throws IOException {
        // Ensure a clean state before each test.
        // 1. Create the target directory if it does not exist.
        if (!targetDir.exists()) {
            assertTrue("Unable to create target directory", targetDir.mkdirs());
        }
        // 2. Remove any leftover output directory or file.
        if (outputDir.exists()) {
            deleteRecursively(outputDir);
        }
    }

    @After
    public void tearDown() throws IOException {
        // Clean everything that might have been created by the tests.
        if (outputDir.exists()) {
            deleteRecursively(outputDir);
        }
        // Do **not** delete the target directory – it may be shared with other
        // tests in the suite. We only clean the output artefacts.
    }

    // -----------------------------------------------------------------------
    // Utility to delete files/directories recursively
    // -----------------------------------------------------------------------
    private void deleteRecursively(File f) throws IOException {
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        if (!f.delete()) {
            throw new IOException("Failed to delete " + f.getAbsolutePath());
        }
    }

    // -----------------------------------------------------------------------
    // 1. Basic functionality – directory is created when missing
    // -----------------------------------------------------------------------
    @Test
    public void testMakeTestOutputDirCreatesDirectoryWhenMissing() {
        // pre‑condition: output directory must not exist
        assertFalse("Output directory should not exist before the call", outputDir.exists());

        // invoke the method under test
        FileTestUtil.makeTestOutputDir();

        // post‑condition: output directory must exist and be a directory
        assertTrue("Output directory should have been created", outputDir.exists());
        assertTrue("Output path should be a directory", outputDir.isDirectory());
    }

    // -----------------------------------------------------------------------
    // 2. No‑op when the output directory already exists
    // -----------------------------------------------------------------------
    @Test
    public void testMakeTestOutputDirWhenDirectoryAlreadyExists() {
        // create the output directory beforehand
        assertTrue("Failed to create output directory for the test", outputDir.mkdirs());

        // invoking the method must **not** throw and must leave the directory intact
        FileTestUtil.makeTestOutputDir();

        // verify the directory is still there
        assertTrue("Output directory should still exist after the call", outputDir.exists());
        assertTrue("Output path should still be a directory", outputDir.isDirectory());
    }

    // -----------------------------------------------------------------------
    // 3. IllegalStateException when the target directory does not exist
    // -----------------------------------------------------------------------
    @Test
    public void testMakeTestOutputDirFailsWhenTargetMissing() throws IOException {
        // Remove the target directory temporarily
        deleteRecursively(targetDir);
        assertFalse("Target directory should be removed for this test", targetDir.exists());

        try {
            FileTestUtil.makeTestOutputDir();
            fail("Expected IllegalStateException because target directory is missing");
        } catch (IllegalStateException e) {
            // verify that the exception message contains the constant name
            assertTrue("Exception message should mention missing target directory",
                    e.getMessage().contains(CoreTestConstants.TARGET_DIR));
        } finally {
            // restore the target directory for the other tests
            assertTrue("Unable to restore target directory after test", targetDir.mkdirs());
        }
    }

    // -----------------------------------------------------------------------
    // 4. IllegalStateException when mkdir() fails (e.g., a file with the same name exists)
    // -----------------------------------------------------------------------
    @Test
    public void testMakeTestOutputDirFailsWhenMkdirReturnsFalse() throws IOException {
        // Ensure target directory exists
        assertTrue("Target directory must exist for this test", targetDir.isDirectory());

        // Create a regular file where the output directory should be – this makes
        // mkdir() return false.
        assertTrue("Failed to create a regular file that blocks mkdir()", outputDir.createNewFile());
        assertTrue("The blocker must be a regular file", outputDir.isFile());

        try {
            FileTestUtil.makeTestOutputDir();
            fail("Expected IllegalStateException because mkdir() could not create the directory");
        } catch (IllegalStateException e) {
            // the message should contain the path we tried to create
            assertTrue("Exception message should contain the failed path",
                    e.getMessage().contains("Failed to create " + outputDir));
        }
    }

    // -----------------------------------------------------------------------
    // Public method list (extracted from FileTestUtil)
    // -----------------------------------------------------------------------
    // 1. public static void makeTestOutputDir()
    // -----------------------------------------------------------------------
}
