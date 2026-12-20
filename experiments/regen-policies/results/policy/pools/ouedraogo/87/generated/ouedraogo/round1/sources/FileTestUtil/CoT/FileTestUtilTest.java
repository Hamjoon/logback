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

public class FileTestUtilTest {

    // Original constant values are saved so they can be restored after each test
    private String originalTargetDir;
    private String originalOutputDirPrefix;

    /**
     * Utility method to overwrite a static final String field via reflection.
     */
    private void setStaticFinalField(Class<?> clazz, String fieldName, String newValue) throws Exception {
        Field field = clazz.getDeclaredField(fieldName);
        field.setAccessible(true);

        // Remove final modifier
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(field, field.getModifiers() & ~java.lang.reflect.Modifier.FINAL);

        field.set(null, newValue);
    }

    @Before
    public void captureOriginalConstants() throws Exception {
        // Capture the original values so we can restore them later
        originalTargetDir = CoreTestConstants.TARGET_DIR;
        originalOutputDirPrefix = CoreTestConstants.OUTPUT_DIR_PREFIX;
    }

    @After
    public void restoreOriginalConstants() throws Exception {
        // Restore original constant values
        setStaticFinalField(CoreTestConstants.class, "TARGET_DIR", originalTargetDir);
        setStaticFinalField(CoreTestConstants.class, "OUTPUT_DIR_PREFIX", originalOutputDirPrefix);
    }

    /**
     * List of public methods (extracted from FileTestUtil):
     *
     * 1. public static void makeTestOutputDir()
     */

    /**
     * Basic successful scenario:
     * - TARGET_DIR exists and is a directory.
     * - OUTPUT_DIR_PREFIX does not exist.
     * - mkdir() succeeds.
     * Expectation: no exception and the output directory is created.
     */
    @Test
    public void testMakeTestOutputDir_successfulCreation() throws Exception {
        // Create a temporary directory to act as TARGET_DIR
        Path tempTarget = Files.createTempDirectory("targetDir");
        // Define the output directory path (inside the temporary target)
        Path tempOutput = tempTarget.resolve("test-output");

        // Override the constants used by FileTestUtil
        setStaticFinalField(CoreTestConstants.class, "TARGET_DIR", tempTarget.toString());
        setStaticFinalField(CoreTestConstants.class, "OUTPUT_DIR_PREFIX", tempOutput.toString());

        // Ensure the output directory does NOT exist before invoking the method
        assertFalse("Pre‑condition: output directory must not exist", Files.exists(tempOutput));

        // Call the method under test
        FileTestUtil.makeTestOutputDir();

        // Verify that the directory has been created
        assertTrue("Output directory should have been created", Files.isDirectory(tempOutput));

        // Clean‑up
        Files.deleteIfExists(tempOutput);
        Files.deleteIfExists(tempTarget);
    }

    /**
     * Scenario where the output directory already exists.
     * Expectation: method completes silently without throwing an exception.
     */
    @Test
    public void testMakeTestOutputDir_outputAlreadyExists() throws Exception {
        Path tempTarget = Files.createTempDirectory("targetDir");
        Path tempOutput = tempTarget.resolve("test-output");
        Files.createDirectory(tempOutput); // pre‑create the output directory

        setStaticFinalField(CoreTestConstants.class, "TARGET_DIR", tempTarget.toString());
        setStaticFinalField(CoreTestConstants.class, "OUTPUT_DIR_PREFIX", tempOutput.toString());

        // No exception should be thrown
        FileTestUtil.makeTestOutputDir();

        // Verify that the directory still exists
        assertTrue(Files.isDirectory(tempOutput));

        // Clean‑up
        Files.deleteIfExists(tempOutput);
        Files.deleteIfExists(tempTarget);
    }

    /**
     * Edge case: TARGET_DIR does not exist.
     * Expectation: IllegalStateException with a message containing the missing directory name.
     */
    @Test
    public void testMakeTestOutputDir_targetDoesNotExist() throws Exception {
        Path nonExistentTarget = Files.createTempDirectory("temp").resolve("nonexistent");
        Path tempOutput = nonExistentTarget.resolve("test-output");

        setStaticFinalField(CoreTestConstants.class, "TARGET_DIR", nonExistentTarget.toString());
        setStaticFinalField(CoreTestConstants.class, "OUTPUT_DIR_PREFIX", tempOutput.toString());

        try {
            FileTestUtil.makeTestOutputDir();
            fail("Expected IllegalStateException because TARGET_DIR does not exist");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains(CoreTestConstants.TARGET_DIR));
        }
    }

    /**
     * Edge case: TARGET_DIR exists but is a regular file (not a directory).
     * Expectation: IllegalStateException indicating the target is not a directory.
     */
    @Test
    public void testMakeTestOutputDir_targetIsFile() throws Exception {
        Path tempDir = Files.createTempDirectory("temp");
        Path tempFileAsTarget = tempDir.resolve("targetFile");
        Files.createFile(tempFileAsTarget); // create a file instead of a directory

        Path tempOutput = tempDir.resolve("test-output");

        setStaticFinalField(CoreTestConstants.class, "TARGET_DIR", tempFileAsTarget.toString());
        setStaticFinalField(CoreTestConstants.class, "OUTPUT_DIR_PREFIX", tempOutput.toString());

        try {
            FileTestUtil.makeTestOutputDir();
            fail("Expected IllegalStateException because TARGET_DIR is not a directory");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains(CoreTestConstants.TARGET_DIR));
        } finally {
            Files.deleteIfExists(tempFileAsTarget);
            Files.deleteIfExists(tempDir);
        }
    }

    /**
     * Edge case: mkdir() returns false (creation fails).
     * This is hard to simulate without mocking, but we can approximate it by making the parent
     * directory read‑only, which causes a failure on many platforms.
     *
     * Expectation: IllegalStateException with a message mentioning the failed directory.
     */
    @Test
    public void testMakeTestOutputDir_mkdirFails() throws Exception {
        Path tempTarget = Files.createTempDirectory("targetDir");
        Path parent = tempTarget.resolve("readonlyParent");
        Files.createDirectory(parent);
        // Make the parent read‑only to impede directory creation
        parent.toFile().setWritable(false);

        Path tempOutput = parent.resolve("test-output");

        setStaticFinalField(CoreTestConstants.class, "TARGET_DIR", tempTarget.toString());
        setStaticFinalField(CoreTestConstants.class, "OUTPUT_DIR_PREFIX", tempOutput.toString());

        try {
            FileTestUtil.makeTestOutputDir();
            fail("Expected IllegalStateException because mkdir() should fail in a read‑only parent");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains("Failed to create"));
        } finally {
            // Restore write permission so the temporary directories can be deleted
            parent.toFile().setWritable(true);
            Files.deleteIfExists(tempOutput);
            Files.deleteIfExists(parent);
            Files.deleteIfExists(tempTarget);
        }
    }
}
