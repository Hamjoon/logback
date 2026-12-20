package ch.qos.logback.core.property;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link FileExistsPropertyDefiner}.
 *
 * <p>The test cases cover:
 * <ul>
 *   <li>basic getter / setter behaviour</li>
 *   <li>normal operation – existing and non‑existing files</li>
 *   <li>edge‑case handling – {@code null}, empty and whitespace‑only paths</li>
 *   <li>verification that {@code getPropertyValue()} returns the expected
 *       string literals {@code "true"} / {@code "false"} or {@code null}
 *       when the path is invalid.</li>
 * </ul>
 *
 * <p>Only the public API of {@code FileExistsPropertyDefiner} and the
 * classes listed in the problem statement are used – no mocking frameworks
 * or additional Logback internals are required.</p>
 */
public class FileExistsPropertyDefinerTest {

    private FileExistsPropertyDefiner definer;
    private File tempFile; // a real temporary file used in some tests

    @Before
    public void setUp() {
        definer = new FileExistsPropertyDefiner();
    }

    @After
    public void tearDown() {
        // clean up the temporary file if it was created
        if (tempFile != null && tempFile.exists()) {
            // ignore result – the test suite does not depend on successful deletion
            tempFile.delete();
        }
        tempFile = null;
    }

    /**
     * Verify that {@code setPath} stores the value and {@code getPath}
     * returns exactly the same value.
     */
    @Test
    public void testSetAndGetPath() {
        String path = "some/irrelevant/path.txt";
        definer.setPath(path);
        assertEquals("Getter should return the path that was set", path, definer.getPath());
    }

    /**
     * When the supplied path points to an existing file,
     * {@code getPropertyValue()} must return the literal string {@code "true"}.
     */
    @Test
    public void testGetPropertyValue_FileExists() throws IOException {
        // create a real temporary file – it will definitely exist on disk
        tempFile = File.createTempFile("FileExistsPropertyDefinerTest", ".tmp");
        // ensure the file is actually created
        assertTrue("Temp file must exist for this test", tempFile.exists());

        definer.setPath(tempFile.getAbsolutePath());
        String result = definer.getPropertyValue();

        assertEquals("Existing file should yield \"true\"", "true", result);
    }

    /**
     * When the supplied path points to a non‑existent file,
     * {@code getPropertyValue()} must return the literal string {@code "false"}.
     */
    @Test
    public void testGetPropertyValue_FileDoesNotExist() {
        // use a path that is highly unlikely to exist
        String nonExistentPath = System.getProperty("java.io.tmpdir") + File.separator + "definitely_not_a_file_"
                + System.nanoTime() + ".tmp";

        // sanity check – the file must not exist
        assertFalse("The test file must not exist", new File(nonExistentPath).exists());

        definer.setPath(nonExistentPath);
        String result = definer.getPropertyValue();

        assertEquals("Non‑existent file should yield \"false\"", "false", result);
    }

    /**
     * If the {@code path} property is {@code null}, the method must log an error
     * and return {@code null}.
     */
    @Test
    public void testGetPropertyValue_NullPath() {
        // do NOT call setPath – the default value is null
        String result = definer.getPropertyValue();

        assertNull("Null path should result in null return value", result);
    }

    /**
     * An empty string for the {@code path} property is treated as invalid.
     * The method must log an error and return {@code null}.
     */
    @Test
    public void testGetPropertyValue_EmptyPath() {
        definer.setPath("");
        String result = definer.getPropertyValue();

        assertNull("Empty path should result in null return value", result);
    }

    /**
     * A path consisting only of whitespace characters is also invalid.
     * The method must log an error and return {@code null}.
     */
    @Test
    public void testGetPropertyValue_WhitespaceOnlyPath() {
        definer.setPath("   \t  \n");
        String result = definer.getPropertyValue();

        assertNull("Whitespace‑only path should result in null return value", result);
    }

    /**
     * A directory that exists should be treated the same as a regular file –
     * {@code exists()} returns {@code true} and the method therefore returns
     * {@code "true"}.
     */
    @Test
    public void testGetPropertyValue_DirectoryExists() {
        // use the system temporary directory – it always exists
        String tempDirPath = System.getProperty("java.io.tmpdir");
        File dir = new File(tempDirPath);
        assertTrue("Temp directory must exist", dir.isDirectory());

        definer.setPath(dir.getAbsolutePath());
        String result = definer.getPropertyValue();

        assertEquals("Existing directory should yield \"true\"", "true", result);
    }
}
