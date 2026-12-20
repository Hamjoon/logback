package ch.qos.logback.core.testUtil;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link FileTestUtil}.
 *
 * <p>The tests cover the following scenarios:</p>
 * <ul>
 *   <li>Successful creation of the test‑output directory when the target directory exists.</li>
 *   <li>Failure of {@code mkdir()} – the method must throw {@link IllegalStateException}.</li>
 *   <li>Missing target directory – an {@link IllegalStateException} is expected.</li>
 *   <li>Target exists but is not a directory – the same exception should be thrown.</li>
 * </ul>
 *
 * <p>All interactions use real {@link java.io.File} objects; no mocking frameworks are employed,
 * in accordance with the problem constraints.</p>
 */
public class FileTestUtilTest {

    /** Original values of the static constants – restored after each test run. */
    private String originalTargetDir;
    private String originalOutputDirPrefix;

    /** Temporary folder that will act as {@code CoreTestConstants.TARGET_DIR}. */
    private Path tempTargetDir;

    /** Path that will act as {@code CoreTestConstants.OUTPUT_DIR_PREFIX}. */
    private Path tempOutputDirPrefix;

    /**
     * Reflectively replace the values of {@code CoreTestConstants.TARGET_DIR}
     * and {@code CoreTestConstants.OUTPUT_DIR_PREFIX} with temporary locations.
     *
     * @throws Exception if reflection fails
     */
    @Before
    public void setUp() throws Exception {
        // Preserve original constant values
        Class<?> constCls = Class.forName("ch.qos.logback.core.testUtil.CoreTestConstants");
        Field targetField = constCls.getDeclaredField("TARGET_DIR");
        Field outputField = constCls.getDeclaredField("OUTPUT_DIR_PREFIX");
        targetField.setAccessible(true);
        outputField.setAccessible(true);
        originalTargetDir = (String) targetField.get(null);
        originalOutputDirPrefix = (String) outputField.get(null);

        // Create a temporary directory that will serve as the target directory
        tempTargetDir = Files.createTempDirectory("logback-test-target");
        // The output directory prefix is a sibling of the target directory
        tempOutputDirPrefix = tempTargetDir.resolve("test-output");

        // Inject the temporary values
        targetField.set(null, tempTargetDir.toAbsolutePath().toString());
        outputField.set(null, tempOutputDirPrefix.toAbsolutePath().toString());
    }

    /**
     * Restore the original constant values and delete any temporary files/folders.
     *
     * @throws Exception if reflection fails
     */
    @After
    public void tearDown() throws Exception {
        // Restore original constants
        Class<?> constCls = Class.forName("ch.qos.logback.core.testUtil.CoreTestConstants");
        Field targetField = constCls.getDeclaredField("TARGET_DIR");
        Field outputField = constCls.getDeclaredField("OUTPUT_DIR_PREFIX");
        targetField.setAccessible(true);
        outputField.setAccessible(true);
        targetField.set(null, originalTargetDir);
        outputField.set(null, originalOutputDirPrefix);

        // Clean up temporary files/directories
        deleteRecursively(tempTargetDir.toFile());
    }

    /** Helper that deletes a file or directory recursively. */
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

    /** 1️⃣ Successful creation of the test‑output directory. */
    @Test
    public void testMakeTestOutputDir_CreatesDirectoryWhenMissing() {
        // Pre‑condition: output directory does NOT exist
        File outputDir = new File(tempOutputDirPrefix.toString());
        assertFalse("Output directory should not exist before test", outputDir.exists());

        // Invoke the method under test
        FileTestUtil.makeTestOutputDir();

        // Post‑condition: directory now exists and is a directory
        assertTrue("Output directory should have been created", outputDir.exists());
        assertTrue("Output directory should be a directory", outputDir.isDirectory());
    }

    /** 2️⃣ {@code mkdir()} returns {@code false} – method must throw {@link IllegalStateException}. */
    @Test
    public void testMakeTestOutputDir_WhenMkdirFails_ThrowsException() throws IOException {
        // Create a regular file at the location where the directory should be created.
        // Because a file already exists, File.mkdir() will return false.
        File blockingFile = new File(tempOutputDirPrefix.toString());
        assertTrue("Unable to create blocking file", blockingFile.createNewFile());

        try {
            FileTestUtil.makeTestOutputDir();
            fail("Expected IllegalStateException because mkdir() should fail");
        } catch (IllegalStateException e) {
            assertTrue("Exception message should contain the output path",
                    e.getMessage().contains("Failed to create"));
        }
    }

    /** 3️⃣ Target directory does not exist – expect {@link IllegalStateException}. */
    @Test
    public void testMakeTestOutputDir_TargetMissing_ThrowsException() throws Exception {
        // Delete the temporary target directory to simulate a missing target
        deleteRecursively(tempTargetDir.toFile());
        assertFalse("Target directory should be removed", tempTargetDir.toFile().exists());

        try {
            FileTestUtil.makeTestOutputDir();
            fail("Expected IllegalStateException because target directory is missing");
        } catch (IllegalStateException e) {
            assertTrue("Exception message should mention TARGET_DIR",
                    e.getMessage().contains(CoreTestConstants.TARGET_DIR + " does not exist"));
        }
    }

    /** 4️⃣ Target exists but is a regular file – same exception as missing directory. */
    @Test
    public void testMakeTestOutputDir_TargetIsFile_ThrowsException() throws IOException {
        // Replace the target directory with a plain file
        deleteRecursively(tempTargetDir.toFile());
        File targetFile = tempTargetDir.toFile();
        assertTrue("Unable to create file that will act as target", targetFile.createNewFile());

        try {
            FileTestUtil.makeTestOutputDir();
            fail("Expected IllegalStateException because target is not a directory");
        } catch (IllegalStateException e) {
            assertTrue("Exception message should mention TARGET_DIR",
                    e.getMessage().contains(CoreTestConstants.TARGET_DIR + " does not exist"));
        }
    }
}
