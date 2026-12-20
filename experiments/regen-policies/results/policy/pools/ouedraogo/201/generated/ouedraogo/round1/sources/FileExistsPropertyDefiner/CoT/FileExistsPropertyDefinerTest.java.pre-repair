package ch.qos.logback.core.property;

import ch.qos.logback.core.PropertyDefinerBase;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

public class FileExistsPropertyDefinerTest {

    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    /**
     * Verify that the getter and setter for the {@code path} property work as expected.
     */
    @Test
    public void testGetSetPath() {
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        String testPath = "/some/fake/path.txt";
        definer.setPath(testPath);
        assertEquals("Getter should return the value set by setter", testPath, definer.getPath());
    }

    /**
     * When the file exists, {@code getPropertyValue()} must return the string "true".
     */
    @Test
    public void testExistingFileReturnsTrue() throws IOException {
        // create a temporary file that definitely exists
        File tempFile = temporaryFolder.newFile("existing.txt");
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setPath(tempFile.getAbsolutePath());

        String result = definer.getPropertyValue();
        assertNotNull("Result should not be null for a valid path", result);
        assertEquals("Existing file should yield \"true\"", "true", result);
    }

    /**
     * Directories are also considered existing files by {@code java.io.File#exists()}.
     * The method should therefore return "true" for an existing directory.
     */
    @Test
    public void testExistingDirectoryReturnsTrue() throws IOException {
        File tempDir = temporaryFolder.newFolder("existingDir");
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setPath(tempDir.getAbsolutePath());

        String result = definer.getPropertyValue();
        assertNotNull("Result should not be null for a valid directory path", result);
        assertEquals("Existing directory should yield \"true\"", "true", result);
    }

    /**
     * When the supplied path does not point to an existing file or directory,
     * {@code getPropertyValue()} must return the string "false".
     */
    @Test
    public void testNonExistingPathReturnsFalse() {
        // construct a path that is very unlikely to exist
        File nonExisting = new File(temporaryFolder.getRoot(), "doesNotExist.txt");
        assertFalse("Pre‑condition: file must not exist", nonExisting.exists());

        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setPath(nonExisting.getAbsolutePath());

        String result = definer.getPropertyValue();
        assertNotNull("Result should not be null for a valid (but non‑existent) path", result);
        assertEquals("Non‑existent file should yield \"false\"", "false", result);
    }

    /**
     * If {@code path} is {@code null}, the method should log an error and return {@code null}.
     */
    @Test
    public void testNullPathReturnsNull() {
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setPath(null);
        assertNull("Null path must result in null return value", definer.getPropertyValue());
    }

    /**
     * If {@code path} is an empty string, the method should log an error and return {@code null}.
     */
    @Test
    public void testEmptyPathReturnsNull() {
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setPath("");
        assertNull("Empty path must result in null return value", definer.getPropertyValue());
    }

    /**
     * If {@code path} consists only of whitespace characters, the method should log an error and return {@code null}.
     */
    @Test
    public void testBlankPathReturnsNull() {
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setPath("   \t\n  ");
        assertNull("Blank (all‑space) path must result in null return value", definer.getPropertyValue());
    }

    /**
     * Verify that the static helper {@code PropertyDefinerBase.booleanAsStr(boolean)} correctly
     * converts boolean values to the expected strings. This is indirectly exercised by the
     * {@code getPropertyValue()} method, but we test it explicitly for completeness.
     */
    @Test
    public void testBooleanAsStrHelper() {
        assertEquals("true", PropertyDefinerBase.booleanAsStr(true));
        assertEquals("false", PropertyDefinerBase.booleanAsStr(false));
    }

    /**
     * Edge case: a path that contains leading/trailing spaces but is otherwise a valid file.
     * The {@code OptionHelper.isNullOrEmptyOrAllSpaces} check should treat it as a *valid* path,
     * therefore the existence check will be performed on the literal string (including spaces)
     * and will most likely return {@code false}. The test confirms this behaviour.
     */
    @Test
    public void testPathWithSpacesIsTreatedAsValid() throws IOException {
        File tempFile = temporaryFolder.newFile("spaced.txt");
        String spacedPath = "  " + tempFile.getAbsolutePath() + "  ";

        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setPath(spacedPath);

        // Because the spaces are part of the path, the file will not be found.
        String result = definer.getPropertyValue();
        assertEquals("Path with surrounding spaces should be considered a distinct (non‑existent) file", "false", result);
    }
}
