package ch.qos.logback.core.testUtil;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;

import static org.junit.Assert.*;

public class FileTestUtilTest {

    private String originalTargetDir;
    private String originalOutputDirPrefix;

    /** Helper to overwrite a static final String field via reflection. */
    private void setCoreTestConstant(String fieldName, String newValue) throws Exception {
        Field field = CoreTestConstants.class.getDeclaredField(fieldName);
        field.setAccessible(true);

        // Remove the final modifier if present
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(field, field.getModifiers() & ~Modifier.FINAL);

        field.set(null, newValue);
    }

    /** Preserve the original values of the constants so the test suite does not pollute the environment. */
    @Before
    public void saveOriginalConstants() throws Exception {
        originalTargetDir = CoreTestConstants.TARGET_DIR;
        originalOutputDirPrefix = CoreTestConstants.OUTPUT_DIR_PREFIX;
    }

    /** Restore the original constant values after each test. */
    @After
    public void restoreOriginalConstants() throws Exception {
        setCoreTestConstant("TARGET_DIR", originalTargetDir);
        setCoreTestConstant("OUTPUT_DIR_PREFIX", originalOutputDirPrefix);
    }

    /** Cleanup any directories/files created during a test. */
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

    @Test
    public void testMakeTestOutputDirCreatesDirectory() throws Exception {
        // Arrange: create a temporary target directory
        File targetDir = Files.createTempDirectory("logback-test-target").toFile();
        setCoreTestConstant("TARGET_DIR", targetDir.getAbsolutePath());

        // Define the output directory (does not exist yet)
        File outputDir = new File(targetDir, "test-output");
        setCoreTestConstant("OUTPUT_DIR_PREFIX", outputDir.getAbsolutePath());

        assertFalse("Output directory should not exist before the call", outputDir.exists());

        // Act
        FileTestUtil.makeTestOutputDir();

        // Assert
        assertTrue("Output directory should have been created", outputDir.exists());
        assertTrue("Output directory should be a directory", outputDir.isDirectory());

        // Cleanup
        deleteRecursively(targetDir);
    }

    @Test
    public void testMakeTestOutputDirWhenOutputAlreadyExists() throws Exception {
        // Arrange
        File targetDir = Files.createTempDirectory("logback-test-target2").toFile();
        setCoreTestConstant("TARGET_DIR", targetDir.getAbsolutePath());

        File outputDir = new File(targetDir, "already-present");
        assertTrue("Pre‑create the output directory", outputDir.mkdirs());
        setCoreTestConstant("OUTPUT_DIR_PREFIX", outputDir.getAbsolutePath());

        // Act – should not throw
        FileTestUtil.makeTestOutputDir();

        // Assert – directory still exists and is a directory
        assertTrue(outputDir.exists());
        assertTrue(outputDir.isDirectory());

        // Cleanup
        deleteRecursively(targetDir);
    }

    @Test
    public void testMakeTestOutputDirTargetMissingThrows() throws Exception {
        // Arrange – point TARGET_DIR to a non‑existent location
        File nonExistent = new File(Files.createTempDirectory("logback-temp").toFile(), "does-not-exist");
        // Delete the directory so the path does not exist
        deleteRecursively(nonExistent);
        setCoreTestConstant("TARGET_DIR", nonExistent.getAbsolutePath());

        // OUTPUT_DIR_PREFIX can be anything; it will never be reached
        setCoreTestConstant("OUTPUT_DIR_PREFIX", new File(nonExistent, "output").getAbsolutePath());

        // Act & Assert
        try {
            FileTestUtil.makeTestOutputDir();
            fail("Expected IllegalStateException because TARGET_DIR does not exist");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains(CoreTestConstants.TARGET_DIR));
        }
    }

    @Test
    public void testMakeTestOutputDirTargetIsFileThrows() throws Exception {
        // Arrange – create a regular file and use its path as TARGET_DIR
        File tempFile = File.createTempFile("logback-target-file", ".tmp");
        setCoreTestConstant("TARGET_DIR", tempFile.getAbsolutePath());

        // OUTPUT_DIR_PREFIX can be anything
        setCoreTestConstant("OUTPUT_DIR_PREFIX", new File(tempFile.getParentFile(), "output").getAbsolutePath());

        // Act & Assert
        try {
            FileTestUtil.makeTestOutputDir();
            fail("Expected IllegalStateException because TARGET_DIR is not a directory");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains(CoreTestConstants.TARGET_DIR));
        } finally {
            // Cleanup
            tempFile.delete();
        }
    }

    @Test
    public void testMakeTestOutputDirMkdirFailsThrows() throws Exception {
        // Arrange – a valid target directory
        File targetDir = Files.createTempDirectory("logback-test-target3").toFile();
        setCoreTestConstant("TARGET_DIR", targetDir.getAbsolutePath());

        // Create a *file* that will act as the parent of the output directory.
        File bogusParent = new File(targetDir.getParentFile(), "bogusParentFile");
        assertTrue("Create a plain file to block mkdir", bogusParent.createNewFile());

        // The output directory is defined as a child of that file.
        File outputDir = new File(bogusParent, "subdir");
        setCoreTestConstant("OUTPUT_DIR_PREFIX", outputDir.getAbsolutePath());

        // Act & Assert – mkdir should return false, leading to IllegalStateException
        try {
            FileTestUtil.makeTestOutputDir();
            fail("Expected IllegalStateException because mkdir() should fail");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().startsWith("Failed to create"));
            assertTrue(e.getMessage().contains(outputDir.getAbsolutePath()));
        } finally {
            // Cleanup
            deleteRecursively(targetDir);
            bogusParent.delete();
        }
    }
}
