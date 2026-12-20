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
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;

/**
 * Unit tests for {@link FileExistsPropertyDefiner}.
 *
 * The tests cover:
 * <ul>
 *   <li>Behaviour when the {@code path} property is {@code null}, empty or whitespace only.</li>
 *   <li>Correct handling of an existing file (should return "true").</li>
 *   <li>Correct handling of a non‑existing file (should return "false").</li>
 *   <li>Simple getter/setter contract for {@code path}.</li>
 * </ul>
 *
 * No mocking of Logback library classes is performed; only real objects are created.
 */
public class FileExistsPropertyDefinerTest {

    /**
     * Helper method to create a temporary file that is guaranteed to exist.
     *
     * @return a {@link File} that exists on the filesystem.
     * @throws IOException if the temporary file cannot be created.
     */
    private File createExistingTempFile() throws IOException {
        File tmp = File.createTempFile("fileExistsPropDefinerTest", ".tmp");
        // Ensure the file really exists (createTempFile already creates it)
        assertTrue("Temp file should exist after creation", tmp.exists());
        // Mark for deletion on JVM exit – does not interfere with the test logic
        tmp.deleteOnExit();
        return tmp;
    }

    /**
     * Helper method to generate a path that does not point to an existing file.
     *
     * @return a string representing a non‑existent file path.
     */
    private String nonExistingFilePath() {
        // Use a random file name in the system temporary directory.
        File candidate = new File(System.getProperty("java.io.tmpdir"),
                "nonexistent_" + System.nanoTime() + ".tmp");
        // Ensure the file really does not exist
        assertFalse("Candidate file must not exist before the test", candidate.exists());
        return candidate.getAbsolutePath();
    }

    @Test
    public void testPathGetterAndSetter() {
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        String testPath = "/some/fake/path.txt";
        definer.setPath(testPath);
        assertEquals("Getter should return the path that was set", testPath, definer.getPath());
    }

    @Test
    public void testGetPropertyValueWhenPathIsNull() {
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setPath(null);
        String result = definer.getPropertyValue();
        assertNull("When path is null, getPropertyValue should return null", result);
    }

    @Test
    public void testGetPropertyValueWhenPathIsEmptyString() {
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setPath("");
        String result = definer.getPropertyValue();
        assertNull("When path is empty, getPropertyValue should return null", result);
    }

    @Test
    public void testGetPropertyValueWhenPathIsAllSpaces() {
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setPath("   \t  ");
        String result = definer.getPropertyValue();
        assertNull("When path consists only of whitespace, getPropertyValue should return null", result);
    }

    @Test
    public void testGetPropertyValueWhenFileExists() throws IOException {
        File tempFile = createExistingTempFile();
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setPath(tempFile.getAbsolutePath());

        String result = definer.getPropertyValue();

        assertEquals("When the file exists, property value must be the string \"true\"",
                "true", result);
    }

    @Test
    public void testGetPropertyValueWhenFileDoesNotExist() {
        String missingPath = nonExistingFilePath();
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setPath(missingPath);

        String result = definer.getPropertyValue();

        assertEquals("When the file does not exist, property value must be the string \"false\"",
                "false", result);
    }

    @Test
    public void testGetPropertyValueAfterChangingPath() throws IOException {
        // First, point to an existing file → should be "true"
        File tempFile = createExistingTempFile();
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setPath(tempFile.getAbsolutePath());
        assertEquals("true", definer.getPropertyValue());

        // Now change to a non‑existing file → should be "false"
        String missingPath = nonExistingFilePath();
        definer.setPath(missingPath);
        assertEquals("false", definer.getPropertyValue());

        // Finally, reset to null → should be null
        definer.setPath(null);
        assertNull(definer.getPropertyValue());
    }
}
