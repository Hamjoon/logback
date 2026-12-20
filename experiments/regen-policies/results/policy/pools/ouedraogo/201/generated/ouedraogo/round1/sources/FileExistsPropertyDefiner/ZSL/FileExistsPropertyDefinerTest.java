package ch.qos.logback.core.property;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;

/**
 * Unit tests for {@link FileExistsPropertyDefiner}.
 *
 * The tests cover:
 * <ul>
 *   <li>Getter / setter for the {@code path} property.</li>
 *   <li>Correct handling of {@code null}, empty and whitespace‑only paths.</li>
 *   <li>Returning {@code "true"} when the referenced file exists.</li>
 *   <li>Returning {@code "false"} when the referenced file does not exist.</li>
 * </ul>
 *
 * No external Logback infrastructure (Context, StatusManager, etc.) is required
 * because the behaviour under test is purely based on the file system and the
 * {@link OptionHelper#isNullOrEmptyOrAllSpaces(String)} utility.
 */
public class FileExistsPropertyDefinerTest {

    private FileExistsPropertyDefiner definer;
    private File tempFile; // used by tests that need an existing file

    @Before
    public void setUp() {
        definer = new FileExistsPropertyDefiner();
    }

    @After
    public void tearDown() {
        if (tempFile != null && tempFile.exists()) {
            // best‑effort cleanup; ignore any failure – the OS will eventually reclaim it
            tempFile.delete();
        }
        tempFile = null;
    }

    /**
     * Verify that {@code setPath} stores the value and {@code getPath} returns it unchanged.
     */
    @Test
    public void testSetAndGetPath() {
        String samplePath = "/some/fake/path.txt";
        definer.setPath(samplePath);
        assertEquals("Getter should return the value set by the setter", samplePath, definer.getPath());
    }

    /**
     * When the supplied path points to an existing file, {@code getPropertyValue}
     * must return the string {@code "true"}.
     */
    @Test
    public void testGetPropertyValueFileExists() throws IOException {
        // Create a real temporary file that will be automatically deleted on JVM exit
        tempFile = File.createTempFile("FileExistsPropertyDefinerTest", ".tmp");
        assertTrue("Temp file must exist before the test runs", tempFile.exists());

        definer.setPath(tempFile.getAbsolutePath());

        String result = definer.getPropertyValue();
        assertEquals("When the file exists the property value must be \"true\"", "true", result);
    }

    /**
     * When the supplied path points to a non‑existent file, {@code getPropertyValue}
     * must return the string {@code "false"}.
     */
    @Test
    public void testGetPropertyValueFileDoesNotExist() throws IOException {
        // Create a temporary file and delete it immediately so the path is guaranteed to be invalid
        tempFile = File.createTempFile("FileExistsPropertyDefinerTest", ".tmp");
        assertTrue("Temp file must exist before deletion", tempFile.exists());
        assertTrue("Deletion of temp file should succeed", tempFile.delete());
        assertFalse("Temp file must no longer exist", tempFile.exists());

        definer.setPath(tempFile.getAbsolutePath());

        String result = definer.getPropertyValue();
        assertEquals("When the file does not exist the property value must be \"false\"", "false", result);
    }

    /**
     * If the {@code path} property is {@code null}, {@code getPropertyValue}
     * must log an error (via {@code addError}) and return {@code null}.
     * The test checks the return value; the internal logging is exercised
     * by the method body and does not affect the outcome.
     */
    @Test
    public void testGetPropertyValueWhenPathIsNull() {
        definer.setPath(null);
        String result = definer.getPropertyValue();
        assertNull("Null path should result in a null property value", result);
    }

    /**
     * If the {@code path} property is an empty string, {@code getPropertyValue}
     * must log an error and return {@code null}.
     */
    @Test
    public void testGetPropertyValueWhenPathIsEmpty() {
        definer.setPath("");
        String result = definer.getPropertyValue();
        assertNull("Empty path should result in a null property value", result);
    }

    /**
     * If the {@code path} property consists only of whitespace characters,
     * {@code getPropertyValue} must log an error and return {@code null}.
     */
    @Test
    public void testGetPropertyValueWhenPathIsBlank() {
        definer.setPath("   \t  \n");
        String result = definer.getPropertyValue();
        assertNull("Blank (all‑spaces) path should result in a null property value", result);
    }

    /**
     * Additional sanity check: a valid absolute path that points to a directory
     * (which also exists) should be treated the same as a regular file – i.e.
     * {@code getPropertyValue} returns {@code "true"}.
     */
    @Test
    public void testGetPropertyValueWhenPathIsExistingDirectory() {
        File directory = new File(System.getProperty("java.io.tmpdir"));
        assertTrue("System temporary directory must exist", directory.isDirectory());

        definer.setPath(directory.getAbsolutePath());

        String result = definer.getPropertyValue();
        assertEquals("Existing directory should be reported as \"true\"", "true", result);
    }
}
