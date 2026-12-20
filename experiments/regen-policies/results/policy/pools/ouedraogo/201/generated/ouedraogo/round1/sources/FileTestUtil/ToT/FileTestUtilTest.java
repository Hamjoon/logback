package ch.qos.logback.core.testUtil;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

public class FileTestUtilTest {

    // -------------------------------------------------------------------------
    // Helper constants – they must match the values used inside CoreTestConstants
    // (logback‑core defines them as below)
    // -------------------------------------------------------------------------
    private static final String TARGET_DIR = "target";
    private static final String OUTPUT_DIR = "target/test-output";

    private final File targetDir = new File(TARGET_DIR);
    private final File outputDir = new File(OUTPUT_DIR);

    /**
     * Ensure a clean environment before each test.
     * <ul>
     *   <li>If {@code target} does not exist, create it as a directory.</li>
     *   <li>If {@code target/test-output} exists (as file or directory), delete it.</li>
     * </ul>
     */
    @Before
    public void setUp() throws IOException {
        // 1) make sure the {@code target} directory exists and is a directory
        if (targetDir.exists()) {
            if (!targetDir.isDirectory()) {
                // a stray file named "target" – delete it and recreate the directory
                assertTrue("Failed to delete file named 'target'", targetDir.delete());
                assertTrue("Failed to create directory 'target'", targetDir.mkdir());
            }
        } else {
            assertTrue("Failed to create directory 'target'", targetDir.mkdir());
        }

        // 2) delete any existing test‑output (file or directory)
        if (outputDir.exists()) {
            deleteRecursively(outputDir);
        }
    }

    /**
     * Clean up everything that was created during the test run.
     */
    @After
    public void tearDown() {
        if (outputDir.exists()) {
            deleteRecursively(outputDir);
        }
        // we keep the {@code target} directory because other tests (outside this
        // class) may rely on it, but we make sure it is empty.
        // If you prefer a full clean‑up, uncomment the following line:
        // deleteRecursively(targetDir);
    }

    /**
     * Recursively delete a file or directory.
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
        assertTrue("Failed to delete " + f.getPath(), f.delete());
    }

    // -------------------------------------------------------------------------
    // 1. Normal path – the output directory does not exist and must be created
    // -------------------------------------------------------------------------
    @Test
    public void makeTestOutputDir_createsDirectoryWhenMissing() {
        // pre‑condition: output directory must not exist
        assertFalse("pre‑condition failed – output dir already exists", outputDir.exists());

        // act
        FileTestUtil.makeTestOutputDir();

        // assert
        assertTrue("Output directory should have been created", outputDir.isDirectory());
    }

    // -------------------------------------------------------------------------
    // 2. Idempotent call – the output directory already exists
    // -------------------------------------------------------------------------
    @Test
    public void makeTestOutputDir_doesNothingWhenDirectoryAlreadyExists() throws IOException {
        // arrange – create the output directory beforehand
        assertTrue("Failed to create output directory", outputDir.mkdir());

        // act – second call must not throw and must leave the directory intact
        FileTestUtil.makeTestOutputDir();

        assertTrue("Output directory should still exist after second call", outputDir.isDirectory());
    }

    // -------------------------------------------------------------------------
    // 3. Failure – the TARGET_DIR does not exist at all
    // -------------------------------------------------------------------------
    @Test
    public void makeTestOutputDir_throwsWhenTargetDirMissing() {
        // arrange – delete the target directory
        deleteRecursively(targetDir);
        assertFalse("Target directory should be removed for this test", targetDir.exists());

        // act & assert
        try {
            FileTestUtil.makeTestOutputDir();
            fail("Expected IllegalStateException because TARGET_DIR does not exist");
        } catch (IllegalStateException e) {
            assertTrue("Exception message must contain the missing directory name",
                    e.getMessage().contains(TARGET_DIR));
        }
    }

    // -------------------------------------------------------------------------
    // 4. Failure – TARGET_DIR exists but is not a directory (it is a regular file)
    // -------------------------------------------------------------------------
    @Test
    public void makeTestOutputDir_throwsWhenTargetIsNotDirectory() throws IOException {
        // arrange – delete any existing target dir and create a plain file named "target"
        deleteRecursively(targetDir);
        assertTrue("Failed to create file named 'target'", targetDir.createNewFile());
        assertTrue("File 'target' must exist", targetDir.isFile());

        // act & assert
        try {
            FileTestUtil.makeTestOutputDir();
            fail("Expected IllegalStateException because TARGET_DIR is not a directory");
        } catch (IllegalStateException e) {
            assertTrue("Exception message must contain the target path",
                    e.getMessage().contains(TARGET_DIR));
        }
    }

    // -------------------------------------------------------------------------
    // 5. Edge case – mkdir() returns false (simulated by making the parent
    //    directory read‑only). On most platforms a read‑only directory prevents
    //    creation of new sub‑directories, causing mkdir() to fail.
    // -------------------------------------------------------------------------
    @Test
    public void makeTestOutputDir_throwsWhenMkdirFails() {
        // arrange – ensure target exists and is writable, then make it read‑only
        assertTrue("Target directory must exist", targetDir.isDirectory());
        boolean madeReadOnly = targetDir.setWritable(false, false);
        assumeTrue("Cannot make target directory read‑only on this platform – test skipped", madeReadOnly);

        // pre‑condition: output directory must not exist
        assertFalse("pre‑condition failed – output dir already exists", outputDir.exists());

        // act & assert
        try {
            FileTestUtil.makeTestOutputDir();
            fail("Expected IllegalStateException because mkdir() should have failed");
        } catch (IllegalStateException e) {
            assertTrue("Exception message must mention failure to create the output directory",
                    e.getMessage().contains("Failed to create"));
        } finally {
            // clean up: restore write permission so @After can delete the folder safely
            targetDir.setWritable(true, false);
        }
    }

    // -------------------------------------------------------------------------
    // Helper to conditionally skip a test when an assumption is not met.
    // -------------------------------------------------------------------------
    private void assumeTrue(boolean condition, String message) {
        if (!condition) {
            System.out.println("ASSUMPTION FAILED – " + message + " – test will be ignored.");
            org.junit.Assume.assumeTrue(condition);
        }
    }
}
