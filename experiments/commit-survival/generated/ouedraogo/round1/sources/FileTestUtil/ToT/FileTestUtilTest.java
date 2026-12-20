package ch.qos.logback.core.testUtil;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

public class FileTestUtilTest {

    /** The directory that represents {@code CoreTestConstants.TARGET_DIR}. */
    private final File targetDir = new File(CoreTestConstants.TARGET_DIR);
    /** The directory (or file) that represents {@code CoreTestConstants.OUTPUT_DIR_PREFIX}. */
    private final File outputDir = new File(CoreTestConstants.OUTPUT_DIR_PREFIX);

    /**
     * Ensure a clean environment before each test:
     * <ul>
     *   <li>create {@code targetDir} as a real directory</li>
     *   <li>delete any existing {@code outputDir} (whether it is a file or a directory)</li>
     * </ul>
     */
    @Before
    public void setUp() throws IOException {
        // make sure the target directory exists and is a directory
        if (targetDir.exists()) {
            if (!targetDir.isDirectory()) {
                // if a file with that name exists, delete it first
                assertTrue("Failed to delete file that masks target dir", targetDir.delete());
            }
        }
        assertTrue("Could not create target directory", targetDir.mkdirs());

        // ensure nothing exists at the output location
        deleteRecursively(outputDir);
    }

    /**
     * Clean up after each test – delete both the target and output locations.
     */
    @After
    public void tearDown() {
        deleteRecursively(outputDir);
        deleteRecursively(targetDir);
    }

    /** Helper that deletes a file or directory recursively. */
    private void deleteRecursively(File f) {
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
        // ignore the boolean result – if deletion fails the subsequent test will fail anyway
        f.delete();
    }

    /**
     * Happy‑path test: {@code targetDir} exists, {@code outputDir} does not exist.
     * The method should create {@code outputDir} without throwing.
     */
    @Test
    public void makeTestOutputDir_createsMissingOutputDirectory() {
        // pre‑condition: output directory must not exist
        assertFalse("Pre‑condition failed: output directory already exists", outputDir.exists());

        // invoke the method under test
        FileTestUtil.makeTestOutputDir();

        // post‑condition: output directory now exists and is a directory
        assertTrue("Output directory was not created", outputDir.exists());
        assertTrue("Output path is not a directory", outputDir.isDirectory());
    }

    /**
     * If the output directory already exists, the method must succeed silently.
     */
    @Test
    public void makeTestOutputDir_whenOutputAlreadyExistsDoesNothing() {
        // create the output directory beforehand
        assertTrue("Failed to create output directory for the test", outputDir.mkdirs());

        // invoke – should not throw
        FileTestUtil.makeTestOutputDir();

        // still exists and is a directory
        assertTrue(outputDir.exists());
        assertTrue(outputDir.isDirectory());
    }

    /**
     * When the target directory does not exist the method must throw an
     * {@link IllegalStateException} with a message that mentions the missing target.
     */
    @Test
    public void makeTestOutputDir_targetDoesNotExist_throwsException() {
        // delete the target directory to simulate the missing case
        deleteRecursively(targetDir);
        assertFalse("Target directory should have been removed", targetDir.exists());

        try {
            FileTestUtil.makeTestOutputDir();
            fail("Expected IllegalStateException because target directory is missing");
        } catch (IllegalStateException e) {
            assertTrue("Exception message should contain the target path",
                    e.getMessage().contains(CoreTestConstants.TARGET_DIR));
        }
    }

    /**
     * When the target path exists but is a regular file (not a directory),
     * the method must also throw an {@link IllegalStateException}.
     */
    @Test
    public void makeTestOutputDir_targetIsFile_throwsException() throws IOException {
        // replace the target directory with a regular file
        deleteRecursively(targetDir);
        assertTrue("Failed to delete target directory", !targetDir.exists());

        // create a plain file with the same name as the target directory
        assertTrue("Could not create file that masks target directory", targetDir.createNewFile());
        assertTrue("Masking file should exist", targetDir.isFile());

        try {
            FileTestUtil.makeTestOutputDir();
            fail("Expected IllegalStateException because target path is a file");
        } catch (IllegalStateException e) {
            assertTrue("Exception message should contain the target path",
                    e.getMessage().contains(CoreTestConstants.TARGET_DIR));
        }
    }

    /**
     * If {@code mkdir()} fails (e.g., because a file with the same name already exists),
     * the method must throw an {@link IllegalStateException} whose message starts
     * with “Failed to create”.
     */
    @Test
    public void makeTestOutputDir_mkdirFails_throwsException() throws IOException {
        // create a regular file where the output directory is supposed to be
        assertTrue("Failed to create masking file for output directory", outputDir.createNewFile());
        assertTrue("Masking file should exist", outputDir.isFile());

        try {
            FileTestUtil.makeTestOutputDir();
            fail("Expected IllegalStateException because mkdir() cannot create a directory over a file");
        } catch (IllegalStateException e) {
            assertTrue("Exception message should start with 'Failed to create'",
                    e.getMessage().startsWith("Failed to create"));
            assertTrue("Exception message should contain the output path",
                    e.getMessage().contains(outputDir.getPath()));
        }
    }
}
