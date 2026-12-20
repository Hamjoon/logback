package ch.qos.logback.core.property;

import ch.qos.logback.core.PropertyDefinerBase;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link FileExistsPropertyDefiner}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>basic getter / setter contract for {@code path}</li>
 *   <li>correct handling of {@code null}, empty and whitespace‑only values</li>
 *   <li>behaviour when the referenced file exists</li>
 *   <li>behaviour when the referenced file does not exist</li>
 * </ul>
 *
 * <p>No external mocking frameworks are used – the tests rely only on the
 * public API of the class under test and on JDK classes.</p>
 */
public class FileExistsPropertyDefinerTest {

    /**
     * JUnit rule that creates a temporary folder for the duration of a test.
     * It guarantees clean‑up after the test finishes.
     */
    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    /**
     * Simple sanity test for the getter / setter pair.
     */
    @Test
    public void testSetAndGetPath() {
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();

        String samplePath = "/some/imaginary/path";
        definer.setPath(samplePath);
        assertEquals("Getter should return the value supplied to the setter",
                samplePath, definer.getPath());
    }

    /**
     * When {@code path} is {@code null} the method must log an error and
     * return {@code null}.
     */
    @Test
    public void testGetPropertyValueWhenPathIsNull() {
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setPath(null);               // explicit null

        String result = definer.getPropertyValue();
        assertNull("Result must be null when path is null", result);
    }

    /**
     * When {@code path} is an empty string the method must log an error and
     * return {@code null}.
     */
    @Test
    public void testGetPropertyValueWhenPathIsEmpty() {
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setPath("");                // empty string

        String result = definer.getPropertyValue();
        assertNull("Result must be null when path is empty", result);
    }

    /**
     * When {@code path} consists only of spaces the method must log an error
     * and return {@code null}.
     */
    @Test
    public void testGetPropertyValueWhenPathIsAllSpaces() {
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setPath("   ");             // spaces only

        String result = definer.getPropertyValue();
        assertNull("Result must be null when path contains only spaces", result);
    }

    /**
     * The method must return the string {@code "true"} when the supplied
     * path points to an existing file.
     */
    @Test
    public void testGetPropertyValueFileExists() throws IOException {
        // Create a temporary file that definitely exists.
        File existingFile = temporaryFolder.newFile("existing.txt");
        assertTrue("Temporary file should exist", existingFile.exists());

        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setPath(existingFile.getAbsolutePath());

        String result = definer.getPropertyValue();
        assertEquals("When the file exists the property value must be \"true\"",
                "true", result);
    }

    /**
     * The method must return the string {@code "false"} when the supplied
     * path points to a non‑existent file.
     */
    @Test
    public void testGetPropertyValueFileDoesNotExist() throws IOException {
        // Create a temporary file and delete it so the path refers to a non‑existent file.
        File tempFile = temporaryFolder.newFile("toBeDeleted.txt");
        assertTrue("File should exist before deletion", tempFile.exists());

        // Delete the file – after this the path points to a non‑existent file.
        assertTrue("Deletion must succeed", tempFile.delete());
        assertFalse("File must no longer exist", tempFile.exists());

        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setPath(tempFile.getAbsolutePath());

        String result = definer.getPropertyValue();
        assertEquals("When the file does not exist the property value must be \"false\"",
                "false", result);
    }

    /**
     * Verify that a relative path is handled correctly – the existence check
     * is performed against the file system exactly as {@link java.io.File}
     * would do.
     */
    @Test
    public void testGetPropertyValueWithRelativePath() throws IOException {
        // Create a temporary file inside the temporary folder.
        File relativeFile = temporaryFolder.newFile("relative.txt");
        assertTrue(relativeFile.exists());

        // Compute a path relative to the temporary folder's parent directory.
        File parent = temporaryFolder.getRoot().getParentFile();
        String relativePath = new File(parent.toURI()).toURI()
                .relativize(relativeFile.toURI()).getPath();

        // Ensure the relative path really points to the same file.
        File check = new File(parent, relativePath);
        assertEquals("Relative path must resolve to the same file", relativeFile.getAbsolutePath(),
                check.getAbsolutePath());

        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setPath(relativePath);

        String result = definer.getPropertyValue();
        assertEquals("Relative path to an existing file must yield \"true\"",
                "true", result);
    }
}
