package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileTestUtil;
import org.junit.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

public class FileTestUtilTest {

    /**
     * Verify that {@code makeTestOutputDir()} creates the output directory when it does not exist.
     * The method should succeed silently and the directory must be present afterwards.
     */
    @Test
    public void testMakeTestOutputDirCreatesDirectoryWhenMissing() throws IOException {
        // Arrange -----------------------------------------------------------
        File targetDir = new File(CoreTestConstants.TARGET_DIR);
        // Ensure the target directory exists and is a directory
        if (!targetDir.exists()) {
            assertTrue("Unable to create target directory for the test", targetDir.mkdirs());
        }
        assertTrue("TARGET_DIR must be a directory", targetDir.isDirectory());

        File outputDir = new File(CoreTestConstants.OUTPUT_DIR_PREFIX);
        // Remove any previous output directory or file with the same name
        if (outputDir.exists()) {
            if (outputDir.isDirectory()) {
                deleteRecursively(outputDir);
            } else {
                assertTrue("Unable to delete stray file before test", outputDir.delete());
            }
        }
        assertFalse("Pre‑condition: output directory must not exist", outputDir.exists());

        // Act ----------------------------------------------------------------
        FileTestUtil.makeTestOutputDir();

        // Assert --------------------------------------------------------------
        assertTrue("Output directory should have been created", outputDir.exists());
        assertTrue("Output path must be a directory", outputDir.isDirectory());

        // Clean up ------------------------------------------------------------
        deleteRecursively(outputDir);
    }

    /**
     * Verify that an {@link IllegalStateException} is thrown when {@code mkdir()}
     * fails (e.g., a regular file already exists with the desired directory name).
     */
    @Test
    public void testMakeTestOutputDirThrowsWhenMkdirFails() throws IOException {
        // Arrange -----------------------------------------------------------
        File targetDir = new File(CoreTestConstants.TARGET_DIR);
        assertTrue("TARGET_DIR must exist for this test", targetDir.mkdirs() || targetDir.isDirectory());

        File outputPath = new File(CoreTestConstants.OUTPUT_DIR_PREFIX);
        // Ensure a regular file occupies the output path
        if (outputPath.exists()) {
            if (outputPath.isDirectory()) {
                deleteRecursively(outputPath);
            } else {
                outputPath.delete();
            }
        }
        assertTrue("Unable to create a file that will block directory creation", outputPath.createNewFile());
        assertTrue("Pre‑condition: output path must be a plain file", outputPath.isFile());

        // Act & Assert -------------------------------------------------------
        try {
            FileTestUtil.makeTestOutputDir();
            fail("Expected IllegalStateException because mkdir() should return false");
        } catch (IllegalStateException e) {
            assertTrue("Exception message should mention failure to create the directory",
                    e.getMessage().contains("Failed to create"));
        } finally {
            // Clean up --------------------------------------------------------
            if (outputPath.isFile()) {
                assertTrue("Failed to delete the blocking file", outputPath.delete());
            }
        }
    }

    /**
     * Verify that an {@link IllegalStateException} is thrown when the target
     * directory does not exist or is not a directory.
     */
    @Test
    public void testMakeTestOutputDirThrowsWhenTargetMissingOrNotDirectory() throws IOException {
        // Arrange -----------------------------------------------------------
        File originalTarget = new File(CoreTestConstants.TARGET_DIR);
        // Rename the original target directory (if it exists) so that the expected path is missing.
        File renamedTarget = new File(CoreTestConstants.TARGET_DIR + "_bak_for_test");
        boolean renamed = false;
        if (originalTarget.exists()) {
            renamed = originalTarget.renameTo(renamedTarget);
            assertTrue("Failed to rename existing TARGET_DIR for the test", renamed);
        }

        try {
            // Act & Assert ---------------------------------------------------
            FileTestUtil.makeTestOutputDir();
            fail("Expected IllegalStateException because TARGET_DIR does not exist");
        } catch (IllegalStateException e) {
            assertTrue("Exception message should mention missing TARGET_DIR",
                    e.getMessage().contains(CoreTestConstants.TARGET_DIR + " does not exist"));
        } finally {
            // Restore the original target directory (if it was renamed)
            if (renamed) {
                assertTrue("Failed to restore original TARGET_DIR after test", renamedTarget.renameTo(originalTarget));
            }
        }
    }

    // -----------------------------------------------------------------------
    // Helper method to delete a directory tree recursively.
    // -----------------------------------------------------------------------
    private static void deleteRecursively(File file) {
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
        assertTrue("Failed to delete " + file.getAbsolutePath(), file.delete());
    }
}
