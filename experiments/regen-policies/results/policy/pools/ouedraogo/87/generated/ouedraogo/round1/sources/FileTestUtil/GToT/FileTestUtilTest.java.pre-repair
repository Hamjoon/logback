package ch.qos.logback.core.testUtil;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link FileTestUtil}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal operation – the output directory is created when it does not exist.</li>
 *   <li>Idempotent behaviour – no exception when the output directory already exists.</li>
 *   <li>Failure when the target directory is missing.</li>
 *   <li>Failure when the target path exists but is not a directory.</li>
 *   <li>Failure when {@code mkdir()} cannot create the output directory.</li>
 * </ul>
 *
 * The constants used by {@code FileTestUtil} are taken from {@code CoreTestConstants}:
 * <ul>
 *   <li>{@code CoreTestConstants.TARGET_DIR} – expected to be {@code "target"}.</li>
 *   <li>{@code CoreTestConstants.OUTPUT_DIR_PREFIX} – expected to be {@code "target/test-output"}.</li>
 * </ul>
 *
 * The test suite creates and cleans up these directories under the project’s working
 * directory so that the production code can be exercised without any mocking.
 */
public class FileTestUtilTest {

    // Paths that mirror the values from CoreTestConstants
    private static final String TARGET_DIR = CoreTestConstants.TARGET_DIR;           // usually "target"
    private static final String OUTPUT_DIR = CoreTestConstants.OUTPUT_DIR_PREFIX;   // usually "target/test-output"

    private final File targetDir = new File(TARGET_DIR);
    private final File outputDir = new File(OUTPUT_DIR);

    /**
     * Ensure a clean environment before each test.
     */
    @Before
    public void setUp() throws IOException {
        // Remove any leftover state from previous runs.
        deleteRecursively(outputDir);
        deleteRecursively(targetDir);

        // Re‑create the mandatory target directory.
        assertTrue("Unable to create target directory", targetDir.mkdirs());
    }

    /**
     * Clean up after each test to avoid side‑effects.
     */
    @After
    public void tearDown() throws IOException {
        // Make the target directory writable again in case a test made it read‑only.
        targetDir.setWritable(true);
        deleteRecursively(outputDir);
        deleteRecursively(targetDir);
    }

    /**
     * Helper that deletes a file or directory recursively.
     */
    private void deleteRecursively(File f) throws IOException {
        if (f == null || !f.exists()) {
            return;
        }
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        if (!f.delete()) {
            throw new IOException("Failed to delete " + f.getAbsolutePath());
        }
    }

    /**
     * Normal case – the output directory does not exist and must be created.
     */
    @Test
    public void testMakeTestOutputDirCreatesDirectoryWhenMissing() {
        // Pre‑condition: output directory must not exist.
        assertFalse("Output directory should not exist before test", outputDir.exists());

        // Exercise the method under test.
        FileTestUtil.makeTestOutputDir();

        // Verify that the directory was created.
        assertTrue("Output directory should have been created", outputDir.exists());
        assertTrue("Output directory should be a directory", outputDir.isDirectory());
    }

    /**
     * Idempotent case – the output directory already exists.
     * The method should complete silently without throwing.
     */
    @Test
    public void testMakeTestOutputDirWhenAlreadyExists() {
        // Arrange: create the output directory beforehand.
        assertTrue("Unable to create output directory", outputDir.mkdirs());
        assertTrue(outputDir.exists());

        // Exercise the method – should not throw.
        FileTestUtil.makeTestOutputDir();

        // Verify that the directory still exists and is a directory.
        assertTrue(outputDir.exists());
        assertTrue(outputDir.isDirectory());
    }

    /**
     * Failure case – the target directory does not exist.
     * Expect an {@link IllegalStateException} with a message containing the target path.
     */
    @Test
    public void testMakeTestOutputDirTargetMissing() {
        // Remove the target directory to simulate the error condition.
        try {
            deleteRecursively(targetDir);
        } catch (IOException e) {
            fail("Failed to delete target directory during test setup: " + e.getMessage());
        }
        assertFalse("Target directory should be missing", targetDir.exists());

        try {
            FileTestUtil.makeTestOutputDir();
            fail("Expected IllegalStateException because target directory is missing");
        } catch (IllegalStateException ise) {
            assertTrue("Exception message should mention the missing target directory",
                    ise.getMessage().contains(CoreTestConstants.TARGET_DIR));
        }
    }

    /**
     * Failure case – the target path exists but is a regular file, not a directory.
     * Expect an {@link IllegalStateException}.
     */
    @Test
    public void testMakeTestOutputDirTargetIsFile() throws IOException {
        // Replace the target directory with a regular file.
        deleteRecursively(targetDir);
        assertTrue("Unable to create file that will replace target directory", targetDir.createNewFile());
        assertTrue("Target path should now be a file", targetDir.isFile());

        try {
            FileTestUtil.makeTestOutputDir();
            fail("Expected IllegalStateException because target path is not a directory");
        } catch (IllegalStateException ise) {
            assertTrue("Exception message should mention the target directory",
                    ise.getMessage().contains(CoreTestConstants.TARGET_DIR));
        }
    }

    /**
     * Failure case – {@code mkdir()} cannot create the output directory.
     * This is simulated by making the parent (target) directory read‑only.
     * The method should throw an {@link IllegalStateException} whose message
     * contains “Failed to create”.
     */
    @Test
    public void testMakeTestOutputDirMkdirFailsThrowsException() {
        // Ensure the output directory does not exist.
        assertFalse(outputDir.exists());

        // Make the target directory read‑only to cause mkdir() to fail.
        assertTrue("Failed to make target directory read‑only", targetDir.setWritable(false));

        try {
            FileTestUtil.makeTestOutputDir();
            fail("Expected IllegalStateException because mkdir() should fail");
        } catch (IllegalStateException ise) {
            assertTrue("Exception message should contain 'Failed to create'",
                    ise.getMessage().contains("Failed to create"));
        } finally {
            // Restore write permission for clean‑up in @After.
            targetDir.setWritable(true);
        }
    }
}
