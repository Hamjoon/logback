/*
 * Comprehensive JUnit‑4 test suite for {@link ch.qos.logback.core.testUtil.FileTestUtil}.
 *
 * The test class verifies:
 *   1. Normal behaviour – the method creates the output directory when it does not exist.
 *   2. No‑op behaviour – when the output directory already exists the method returns silently.
 *   3. Error handling – an {@link IllegalStateException} is thrown if the target directory
 *      is missing or is not a directory.
 *
 * The tests operate only on the file‑system locations referenced by
 * {@code CoreTestConstants.TARGET_DIR} and {@code CoreTestConstants.OUTPUT_DIR_PREFIX},
 * creating and cleaning them under the test’s working directory. No external libraries
 * (apart from JUnit 4 and Hamcrest) are used, and no mocking is performed – real
 * {@link java.io.File} objects are exercised.
 */

package ch.qos.logback.core.testUtil;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

public class FileTestUtilTest {

    /** Shortcut to the directory that must exist for the utility to work. */
    private static final File TARGET_DIR = new File(CoreTestConstants.TARGET_DIR);
    /** The directory that {@code makeTestOutputDir()} is supposed to create. */
    private static final File OUTPUT_DIR = new File(CoreTestConstants.OUTPUT_DIR_PREFIX);

    /**
     * Recursively delete a file or directory if it exists.
     */
    private static void deleteRecursively(File f) {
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
        // ignore the boolean result – if deletion fails the subsequent test will also fail
        f.delete();
    }

    /**
     * Ensure a clean environment before each test.
     */
    @Before
    public void setUp() throws IOException {
        // Remove any leftovers from previous runs
        deleteRecursively(OUTPUT_DIR);
        deleteRecursively(TARGET_DIR);
        // Re‑create a fresh, empty target directory – required for the “happy path”
        assertTrue("Unable to create target directory", TARGET_DIR.mkdirs());
    }

    /**
     * Clean up after each test so that the file‑system is left untouched.
     */
    @After
    public void tearDown() {
        deleteRecursively(OUTPUT_DIR);
        deleteRecursively(TARGET_DIR);
    }

    /**
     * Happy‑path test: the target directory exists, the output directory does not.
     * The method must create the output directory.
     */
    @Test
    public void testMakeTestOutputDir_createsMissingOutputDirectory() {
        // Pre‑condition: output directory must not exist
        assertFalse("Output directory should not exist before the call", OUTPUT_DIR.exists());

        // Exercise the method under test
        FileTestUtil.makeTestOutputDir();

        // Verify: the directory has been created
        assertTrue("Output directory should have been created", OUTPUT_DIR.exists());
        assertTrue("Output path should be a directory", OUTPUT_DIR.isDirectory());
    }

    /**
     * If the output directory already exists the method should simply return
     * without throwing an exception.
     */
    @Test
    public void testMakeTestOutputDir_outputAlreadyExists_isNoOp() {
        // Create the output directory beforehand
        assertTrue("Unable to pre‑create output directory", OUTPUT_DIR.mkdirs());

        // Call the method – no exception is expected
        FileTestUtil.makeTestOutputDir();

        // Verify that the directory still exists and is untouched
        assertTrue("Output directory must still exist after the call", OUTPUT_DIR.exists());
        assertTrue("Output path must still be a directory", OUTPUT_DIR.isDirectory());
    }

    /**
     * When the {@code TARGET_DIR} does not exist the utility must fail with an
     * {@link IllegalStateException}.
     */
    @Test(expected = IllegalStateException.class)
    public void testMakeTestOutputDir_targetMissing_throwsException() {
        // Remove the target directory to simulate the error condition
        deleteRecursively(TARGET_DIR);
        assertFalse("Target directory should be removed for this test", TARGET_DIR.exists());

        // This call must throw IllegalStateException
        FileTestUtil.makeTestOutputDir();
    }

    /**
     * When the {@code TARGET_DIR} exists but is a regular file (not a directory)
     * the utility must also fail with an {@link IllegalStateException}.
     */
    @Test(expected = IllegalStateException.class)
    public void testMakeTestOutputDir_targetIsFile_throwsException() throws IOException {
        // Replace the directory with a plain file
        deleteRecursively(TARGET_DIR);
        assertTrue("Unable to create file that masks the target directory", TARGET_DIR.createNewFile());
        assertTrue("Target path must be a file now", TARGET_DIR.isFile());

        // This call must throw IllegalStateException
        FileTestUtil.makeTestOutputDir();
    }

    /**
     * Edge case: the call to {@code mkdir()} returns {@code false}.
     * This can happen when the parent directory is not writable.
     * The test creates a read‑only parent directory to force the failure.
     *
     * Note: On some platforms (e.g., Windows) setting a directory read‑only does
     * not prevent sub‑directory creation. The test therefore guards against
     * unexpected success and only asserts the exception when the failure is
     * observed.
     */
    @Test
    public void testMakeTestOutputDir_mkdirFails_throwsException() {
        // Make the parent of the output directory read‑only to provoke a failure
        File parent = OUTPUT_DIR.getParentFile();
        assertTrue("Parent directory must exist", parent.mkdirs());
        assertTrue("Unable to make parent directory read‑only", parent.setWritable(false, false));

        // Ensure the output directory does not already exist
        deleteRecursively(OUTPUT_DIR);
        assertFalse("Output directory must not exist before the call", OUTPUT_DIR.exists());

        try {
            FileTestUtil.makeTestOutputDir();
            // If no exception is thrown, verify that the directory was actually created.
            // On platforms where the mkdir still succeeds the test is considered passed.
            assertTrue("Output directory should have been created on this platform", OUTPUT_DIR.isDirectory());
        } catch (IllegalStateException e) {
            // Expected on platforms where mkdir() fails because the parent is not writable
            assertThat(e.getMessage(), org.hamcrest.Matchers.containsString("Failed to create"));
        } finally {
            // Restore write permission so the tear‑down can delete the directory tree
            parent.setWritable(true, false);
        }
    }
}
