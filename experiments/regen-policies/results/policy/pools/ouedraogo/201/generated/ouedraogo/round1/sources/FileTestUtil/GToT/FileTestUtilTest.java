package ch.qos.logback.core.testUtil;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

public class FileTestUtilTest {

    // -----------------------------------------------------------------
    // Helper methods
    // -----------------------------------------------------------------
    /**
     * Recursively delete a file/directory tree.
     */
    private static void deleteRecursively(File f) {
        if (f == null || !f.exists()) {
            return;
        }
        if (f.isDirectory()) {
            for (File child : f.listFiles()) {
                deleteRecursively(child);
            }
        }
        //noinspection ResultOfMethodCallIgnored
        f.delete();
    }

    private File targetDir;
    private File outputDir;

    @Before
    public void setUp() throws IOException {
        // Ensure the environment matches CoreTestConstants values.
        // CoreTestConstants.TARGET_DIR is expected to be a relative path like "target".
        // CoreTestConstants.OUTPUT_DIR_PREFIX is expected to be something like "target/test-output".
        targetDir = new File(CoreTestConstants.TARGET_DIR);
        outputDir = new File(CoreTestConstants.OUTPUT_DIR_PREFIX);

        // Clean any leftover state from previous runs.
        deleteRecursively(outputDir);
        deleteRecursively(targetDir);
        // Re‑create the target directory (as a directory, not a file).
        assertTrue("Unable to create target dir", targetDir.mkdirs());
        // At this point outputDir must NOT exist.
        assertFalse("Output dir should not exist before test", outputDir.exists());
    }

    @After
    public void tearDown() {
        // Remove everything we created to leave a clean filesystem.
        deleteRecursively(outputDir);
        deleteRecursively(targetDir);
    }

    // -----------------------------------------------------------------
    // 1. Basic successful case – the method creates the output directory.
    // -----------------------------------------------------------------
    @Test
    public void testMakeTestOutputDirCreatesOutputDir() {
        // Preconditions verified by setUp()
        assertTrue("Target dir must exist and be a directory", targetDir.isDirectory());
        assertFalse("Output dir must not exist initially", outputDir.exists());

        // Call the method under test.
        FileTestUtil.makeTestOutputDir();

        // Verify that the output directory now exists and is a directory.
        assertTrue("Output directory should have been created", outputDir.isDirectory());
    }

    // -----------------------------------------------------------------
    // 2. When the target directory does NOT exist → IllegalStateException.
    // -----------------------------------------------------------------
    @Test(expected = IllegalStateException.class)
    public void testMakeTestOutputDirWhenTargetMissingThrows() {
        // Remove the target directory before invoking the method.
        deleteRecursively(targetDir);
        assertFalse("Target dir should be missing", targetDir.exists());

        // This call must throw IllegalStateException with a message containing TARGET_DIR.
        FileTestUtil.makeTestOutputDir();
    }

    // -----------------------------------------------------------------
    // 3. When the target path exists but is a regular file → IllegalStateException.
    // -----------------------------------------------------------------
    @Test(expected = IllegalStateException.class)
    public void testMakeTestOutputDirWhenTargetIsFileThrows() throws IOException {
        // Replace the target directory with a regular file.
        deleteRecursively(targetDir);
        assertTrue("Target dir should be removed", !targetDir.exists());

        // Create a plain file with the same name as the expected target directory.
        assertTrue("Unable to create file representing target", targetDir.createNewFile());
        assertTrue("Target path must now be a file", targetDir.isFile());

        // Invocation must throw.
        FileTestUtil.makeTestOutputDir();
    }

    // -----------------------------------------------------------------
    // 4. When the output directory already exists → method should succeed silently.
    // -----------------------------------------------------------------
    @Test
    public void testMakeTestOutputDirWhenOutputDirAlreadyExistsDoesNotThrow() {
        // Pre‑create the output directory.
        assertTrue("Unable to create output dir before test", outputDir.mkdirs());
        assertTrue("Output dir must be a directory", outputDir.isDirectory());

        // The method should not attempt to create it again and must not throw.
        FileTestUtil.makeTestOutputDir();

        // Verify that the directory is still present.
        assertTrue("Output directory must still exist after call", outputDir.isDirectory());
    }

    // -----------------------------------------------------------------
    // 5. Edge case: output directory exists as a *file* (mkdir() would fail).
    //    According to the implementation, the method checks `!testoutput.exists()`
    //    before calling `mkdir()`. Since the file exists, the method will skip
    //    the mkdir() call and will NOT throw, even though the path is not a directory.
    //    This test documents that behaviour.
    // -----------------------------------------------------------------
    @Test
    public void testMakeTestOutputDirWhenOutputPathIsFileDoesNotAttemptMkdir() throws IOException {
        // Create a regular file where the output directory should be.
        assertTrue("Unable to create file at output path", outputDir.createNewFile());
        assertTrue("Output path must now be a file", outputDir.isFile());

        // The method should NOT throw because it sees the path as existing.
        FileTestUtil.makeTestOutputDir();

        // The path should still be a file (no conversion to directory).
        assertTrue("Output path must remain a file", outputDir.isFile());
    }
}
