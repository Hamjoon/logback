package ch.qos.logback.core.testUtil;

// ---------------------------------------------------------------------------
// Imports
// ---------------------------------------------------------------------------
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
 * JUnit4 test suite for {@link FileTestUtil}.
 *
 * <p>This test class covers:
 * <ul>
 *   <li>normal successful creation of the test‑output directory</li>
 *   <li>the case where the output directory already exists</li>
 *   <li>error handling when the target directory does not exist</li>
 *   <li>error handling when the target path exists but is not a directory</li>
 *   <li>error handling when {@code mkdir()} fails (e.g. a file with the same
 *   name already exists)</li>
 * </ul>
 * </p>
 *
 * <p>Because {@code FileTestUtil} uses static constants from
 * {@code CoreTestConstants}, the tests modify those constants via reflection
 * to point to temporary locations created for each test run.</p>
 */
public class FileTestUtilTest {

    // -----------------------------------------------------------------------
    // Test fixtures
    // -----------------------------------------------------------------------
    private Path tempRoot;               // root temporary directory for a test
    private Path targetDir;              // simulated CoreTestConstants.TARGET_DIR
    private Path outputDir;              // simulated CoreTestConstants.OUTPUT_DIR_PREFIX

    // -----------------------------------------------------------------------
    // Helper to overwrite a static final String field via reflection
    // -----------------------------------------------------------------------
    private static void setFinalStatic(Field field, Object newValue) throws Exception {
        field.setAccessible(true);

        // Remove final modifier (works on most JVMs)
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(field, field.getModifiers() & ~java.lang.reflect.Modifier.FINAL);

        field.set(null, newValue);
    }

    /**
     * Prepare a clean temporary directory hierarchy and point the constants
     * used by {@link FileTestUtil} to it.
     */
    @Before
    public void setUp() throws Exception {
        // 1️⃣ create a fresh temporary root folder
        tempRoot = Files.createTempDirectory("FileTestUtilTest");
        targetDir = tempRoot.resolve("target");
        outputDir = tempRoot.resolve("output");

        // 2️⃣ create the target directory – the “happy‑path” requirement
        Files.createDirectory(targetDir);

        // 3️⃣ inject the temporary paths into CoreTestConstants
        setFinalStatic(CoreTestConstants.class.getDeclaredField("TARGET_DIR"), targetDir.toString());
        setFinalStatic(CoreTestConstants.class.getDeclaredField("OUTPUT_DIR_PREFIX"), outputDir.toString());
    }

    /**
     * Clean up everything that was created under {@code tempRoot}.
     */
    @After
    public void tearDown() throws IOException {
        // Recursively delete the temporary hierarchy
        deleteRecursively(tempRoot.toFile());
    }

    private void deleteRecursively(File file) {
        if (file.isDirectory()) {
            for (File child : file.listFiles()) {
                deleteRecursively(child);
            }
        }
        file.delete();
    }

    // -----------------------------------------------------------------------
    // 1️⃣  Public method signature extraction (documented for completeness)
    // -----------------------------------------------------------------------
    /*
     * public static void makeTestOutputDir()
     */

    // -----------------------------------------------------------------------
    // 2️⃣  Basic successful execution test
    // -----------------------------------------------------------------------
    @Test
    public void testMakeTestOutputDir_createsOutputWhenMissing() {
        // Preconditions: output directory does NOT exist
        assertFalse("Output directory must not exist before the call", outputDir.toFile().exists());

        // Exercise
        FileTestUtil.makeTestOutputDir();

        // Verify: the directory has been created
        assertTrue("Output directory should have been created", outputDir.toFile().exists());
        assertTrue("Output path should be a directory", outputDir.toFile().isDirectory());
    }

    // -----------------------------------------------------------------------
    // 3️⃣  Output directory already exists – method should be a no‑op
    // -----------------------------------------------------------------------
    @Test
    public void testMakeTestOutputDir_outputAlreadyExists() throws IOException {
        // Create the output directory beforehand
        Files.createDirectory(outputDir);
        assertTrue(outputDir.toFile().exists());

        // Exercise – should NOT throw
        FileTestUtil.makeTestOutputDir();

        // Verify – still exists and is a directory
        assertTrue(outputDir.toFile().exists());
        assertTrue(outputDir.toFile().isDirectory());
    }

    // -----------------------------------------------------------------------
    // 4️⃣  Target directory does NOT exist – expect IllegalStateException
    // -----------------------------------------------------------------------
    @Test(expected = IllegalStateException.class)
    public void testMakeTestOutputDir_targetDoesNotExist() throws Exception {
        // Remove the target directory
        deleteRecursively(targetDir.toFile());
        assertFalse("Target directory must be absent", targetDir.toFile().exists());

        // Exercise – should throw
        FileTestUtil.makeTestOutputDir();
    }

    // -----------------------------------------------------------------------
    // 5️⃣  Target path exists but is a regular file – expect IllegalStateException
    // -----------------------------------------------------------------------
    @Test(expected = IllegalStateException.class)
    public void testMakeTestOutputDir_targetIsFile() throws IOException {
        // Replace the directory with a plain file
        deleteRecursively(targetDir.toFile());
        Files.createFile(targetDir);
        assertTrue("Target path must be a file now", targetDir.toFile().isFile());

        // Exercise – should throw
        FileTestUtil.makeTestOutputDir();
    }

    // -----------------------------------------------------------------------
    // 6️⃣  mkdir() fails (simulated by a file occupying the output path)
    // -----------------------------------------------------------------------
    @Test
    public void testMakeTestOutputDir_mkdirFails() throws IOException {
        // Create a regular file where the output directory should be.
        Files.createFile(outputDir);
        assertTrue("A file now occupies the output path", outputDir.toFile().isFile());

        try {
            FileTestUtil.makeTestOutputDir();
            fail("Expected IllegalStateException because mkdir() cannot succeed when a file exists");
        } catch (IllegalStateException e) {
            // Verify that the message mentions the failing path
            assertTrue(e.getMessage().contains("Failed to create"));
            assertTrue(e.getMessage().contains(outputDir.toString()));
        }
    }
}
