package ch.qos.logback.core.property;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

public class FileExistsPropertyDefinerTest {

    private FileExistsPropertyDefiner definer;

    private File tempFile;
    private File tempDir;

    @Before
    public void setUp() throws IOException {
        definer = new FileExistsPropertyDefiner();

        // create a temporary file that will be deleted after the test
        tempFile = File.createTempFile("logback-test-file", ".tmp");
        tempFile.deleteOnExit();

        // create a temporary directory
        tempDir = new File(System.getProperty("java.io.tmpdir"),
                "logback-test-dir-" + System.nanoTime());
        assertTrue("Failed to create temporary directory", tempDir.mkdir());
        tempDir.deleteOnExit();
    }

    @After
    public void tearDown() {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
        if (tempDir != null && tempDir.exists()) {
            tempDir.delete();
        }
    }

    /*** 1. getPath / setPath ***/
    @Test
    public void testSetAndGetPath() {
        String path = "/some/fictional/path";
        definer.setPath(path);
        assertEquals("The getter should return the value set by the setter", path, definer.getPath());
    }

    /*** 2. getPropertyValue – file exists ***/
    @Test
    public void testGetPropertyValueWhenFileExists() {
        definer.setPath(tempFile.getAbsolutePath());
        String result = definer.getPropertyValue();
        assertEquals("When the file exists, property value must be \"true\"", "true", result);
    }

    /*** 3. getPropertyValue – directory exists ***/
    @Test
    public void testGetPropertyValueWhenDirectoryExists() {
        definer.setPath(tempDir.getAbsolutePath());
        String result = definer.getPropertyValue();
        assertEquals("When the directory exists, property value must be \"true\"", "true", result);
    }

    /*** 4. getPropertyValue – file does NOT exist ***/
    @Test
    public void testGetPropertyValueWhenFileDoesNotExist() {
        // construct a path that does not point to an existing file
        File nonExisting = new File(tempFile.getParentFile(),
                "nonExisting-" + System.nanoTime() + ".tmp");
        assertFalse("Sanity check – the file must not exist", nonExisting.exists());

        definer.setPath(nonExisting.getAbsolutePath());
        String result = definer.getPropertyValue();
        assertEquals("When the file does not exist, property value must be \"false\"",
                "false", result);
    }

    /*** 5. getPropertyValue – null path ***/
    @Test
    public void testGetPropertyValueWhenPathIsNull() {
        definer.setPath(null);
        String result = definer.getPropertyValue();
        assertNull("When path is null, getPropertyValue should return null", result);
    }

    /*** 6. getPropertyValue – empty string path ***/
    @Test
    public void testGetPropertyValueWhenPathIsEmpty() {
        definer.setPath("");
        String result = definer.getPropertyValue();
        assertNull("When path is empty, getPropertyValue should return null", result);
    }

    /*** 7. getPropertyValue – whitespace-only path ***/
    @Test
    public void testGetPropertyValueWhenPathIsWhitespace() {
        definer.setPath("   ");
        String result = definer.getPropertyValue();
        // whitespace is not considered null/empty by OptionHelper, so the file check runs.
        // No file with that name exists, therefore the result must be "false".
        assertEquals("Whitespace‑only path should be treated as a normal (non‑existent) path",
                "false", result);
    }
}
