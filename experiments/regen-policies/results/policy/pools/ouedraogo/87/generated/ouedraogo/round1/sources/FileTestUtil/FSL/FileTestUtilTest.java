package ch.qos.logback.core.testUtil;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.testUtil.FileTestUtil;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;

/**
 * Comprehensive tests for {@link FileTestUtil#makeTestOutputDir()}.
 *
 * The tests manipulate the file system inside the JVM's temporary directory
 * and temporarily overwrite the static fields of {@code CoreTestConstants}
 * (TARGET_DIR and OUTPUT_DIR_PREFIX) via reflection.  After each test the
 * temporary files/directories are removed and the original constant values
 * are restored.
 */
public class FileTestUtilTest {

    // Original values of the CoreTestConstants fields – restored after each test.
    private String originalTargetDir;
    private String originalOutputDirPrefix;

    // Temporary directory used as the "target" for the duration of a test.
    private File tempTargetDir;

    // Helper to set a static field (even if it is declared final) via reflection.
    private static void setStaticField(Class<?> clazz, String fieldName, String value) throws Exception {
        Field field = clazz.getDeclaredField(fieldName);
        field.setAccessible(true);

        // Remove final modifier if present (Java 12+ requires additional handling, but this works for typical JDKs).
        java.lang.reflect.Modifier modifiers = java.lang.reflect.Modifier.class
                .getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.setInt(field, field.getModifiers() & ~java.lang.reflect.Modifier.FINAL);

        field.set(null, value);
    }

    @Before
    public void setUp() throws Exception {
        // Preserve original constants.
        originalTargetDir = CoreTestConstants.TARGET_DIR;
        originalOutputDirPrefix = CoreTestConstants.OUTPUT_DIR_PREFIX;

        // Create a fresh temporary directory that will act as the "target".
        tempTargetDir = createTempDirectory("FileTestUtilTest_target");
        // By default make the output directory a sub‑directory of the temporary directory.
        setStaticField(CoreTestConstants.class, "TARGET_DIR", tempTargetDir.getAbsolutePath());
        setStaticField(CoreTestConstants.class, "OUTPUT_DIR_PREFIX",
                new File(tempTargetDir, "test-output").getAbsolutePath());
    }

    @After
    public void tearDown() throws Exception {
        // Restore original constants.
        setStaticField(CoreTestConstants.class, "TARGET_DIR", originalTargetDir);
        setStaticField(CoreTestConstants.class, "OUTPUT_DIR_PREFIX", originalOutputDirPrefix);

        // Recursively delete the temporary target directory (and everything under it).
        deleteRecursively(tempTargetDir);
    }

    /** Utility: create a temporary directory that will be deleted after the test. */
    private static File createTempDirectory(String prefix) throws IOException {
        File temp = File.createTempFile(prefix, Long.toString(System.nanoTime()));
        if (!temp.delete()) {
            throw new IOException("Could not delete temp file: " + temp.getAbsolutePath());
        }
        if (!temp.mkdir()) {
            throw new IOException("Could not create temp directory: " + temp.getAbsolutePath());
        }
        return temp;
    }

    /** Utility: delete a file or directory recursively. */
    private static void deleteRecursively(File f) {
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
    public void testCreatesOutputDirWhenNotExisting() {
        File outputDir = new File(CoreTestConstants.OUTPUT_DIR_PREFIX);
        assertFalse("Pre‑condition: output dir must not exist", outputDir.exists());

        // Exercise the method under test.
        FileTestUtil.makeTestOutputDir();

        // Verify that the directory was created.
        assertTrue("Output directory should be created", outputDir.isDirectory());
    }

    @Test
    public void testDoesNotFailWhenOutputDirAlreadyExists() {
        File outputDir = new File(CoreTestConstants.OUTPUT_DIR_PREFIX);
        assertTrue("Pre‑condition: we must be able to create the output dir", outputDir.mkdir());

        // Call the method – it should simply return without exception.
        FileTestUtil.makeTestOutputDir();

        // Ensure the directory still exists and is a directory.
        assertTrue("Output directory must still exist", outputDir.isDirectory());
    }

    @Test
    public void testFailsWhenMkdirReturnsFalse() throws Exception {
        // Simulate a situation where mkdir() cannot succeed:
        // Create a regular file with the same name as the intended output directory.
        File outputDir = new File(CoreTestConstants.OUTPUT_DIR_PREFIX);
        assertTrue("Pre‑condition: parent directory must exist", outputDir.getParentFile().mkdirs());
        assertTrue("Create a file that blocks mkdir()", outputDir.createNewFile());

        // The method should now throw IllegalStateException because mkdir() returns false.
        try {
            FileTestUtil.makeTestOutputDir();
            fail("Expected IllegalStateException due to mkdir() failure");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains("Failed to create"));
        }
    }

    @Test
    public void testFailsWhenTargetDoesNotExist() throws Exception {
        // Point TARGET_DIR to a non‑existent location.
        File nonExistent = new File(tempTargetDir, "nonexistent");
        assertFalse("Make sure the directory truly does not exist", nonExistent.exists());

        setStaticField(CoreTestConstants.class, "TARGET_DIR", nonExistent.getAbsolutePath());

        try {
            FileTestUtil.makeTestOutputDir();
            fail("Expected IllegalStateException because target does not exist");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains(CoreTestConstants.TARGET_DIR + " does not exist"));
        }
    }

    @Test
    public void testFailsWhenTargetIsNotADirectory() throws Exception {
        // Replace the target directory with a regular file.
        File targetFile = new File(tempTargetDir, "targetFile");
        assertTrue("Create a file that will replace the target directory", targetFile.createNewFile());

        setStaticField(CoreTestConstants.class, "TARGET_DIR", targetFile.getAbsolutePath());

        try {
            FileTestUtil.makeTestOutputDir();
            fail("Expected IllegalStateException because target is not a directory");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains(CoreTestConstants.TARGET_DIR + " does not exist"));
        }
    }
}
