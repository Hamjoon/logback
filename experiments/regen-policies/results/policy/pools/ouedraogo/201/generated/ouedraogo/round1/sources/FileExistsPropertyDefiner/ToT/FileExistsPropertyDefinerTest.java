package ch.qos.logback.core.property;

import ch.qos.logback.core.PropertyDefinerBase;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link FileExistsPropertyDefiner}.
 *
 * The tests cover:
 * <ul>
 *   <li>Simple getter / setter contract for {@code path}.</li>
 *   <li>Behaviour when {@code path} is {@code null}, empty or whitespace only – an error must be logged and {@code null} returned.</li>
 *   <li>Behaviour when the supplied {@code path} points to an existing file – the property value must be the string {@code "true"}.</li>
 *   <li>Behaviour when the supplied {@code path} points to a non‑existent file – the property value must be the string {@code "false"}.</li>
 * </ul>
 *
 * No external mocking of Logback internals is performed; we instantiate real objects
 * and only use Mockito to spy on the concrete {@link FileExistsPropertyDefiner}
 * instance in order to verify that {@code addError} is invoked with the expected message.
 */
public class FileExistsPropertyDefinerTest {

    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    /**
     * Verifies that the getter and setter for the {@code path} property work as expected.
     */
    @Test
    public void testGetSetPath() {
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        String samplePath = "/some/fake/path.txt";
        definer.setPath(samplePath);
        assertEquals(samplePath, definer.getPath());
    }

    /**
     * Helper that creates a spied instance and asserts that a {@code null} return value
     * is accompanied by the correct error message.
     */
    private void assertErrorWhenPathInvalid(String description, String path) {
        FileExistsPropertyDefiner real = new FileExistsPropertyDefiner();
        FileExistsPropertyDefiner spy = Mockito.spy(real);

        // set the path (may be null / empty / blanks)
        spy.setPath(path);

        // invoke the method under test
        String result = spy.getPropertyValue();

        // contract: null result and a specific error message
        assertNull("Result should be null when " + description, result);
        verify(spy, times(1)).addError("The \"path\" property must be set.");
    }

    @Test
    public void testGetPropertyValueWhenPathIsNull() {
        assertErrorWhenPathInvalid("path is null", null);
    }

    @Test
    public void testGetPropertyValueWhenPathIsEmptyString() {
        assertErrorWhenPathInvalid("path is an empty string", "");
    }

    @Test
    public void testGetPropertyValueWhenPathIsBlankSpaces() {
        assertErrorWhenPathInvalid("path contains only spaces", "   ");
    }

    /**
     * When the supplied path points to an existing file the method must return the string
     * {@code "true"}.
     */
    @Test
    public void testGetPropertyValueFileExists() throws IOException {
        // create a temporary file that definitely exists
        File tempFile = temporaryFolder.newFile("existing.txt");
        assertTrue("Temporary file should exist", tempFile.exists());

        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setPath(tempFile.getAbsolutePath());

        String value = definer.getPropertyValue();

        assertEquals("true", value);
    }

    /**
     * When the supplied path does **not** point to an existing file the method must return
     * the string {@code "false"}.
     */
    @Test
    public void testGetPropertyValueFileDoesNotExist() throws IOException {
        // create a temporary file and immediately delete it so the path is guaranteed to be absent
        File tempFile = temporaryFolder.newFile("toBeDeleted.txt");
        assertTrue(tempFile.delete());
        assertFalse("File must have been deleted", tempFile.exists());

        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setPath(tempFile.getAbsolutePath());

        String value = definer.getPropertyValue();

        assertEquals("false", value);
    }

    /**
     * A directory is also a file in the Java API; the property should evaluate to {@code "true"}
     * when the path points to an existing directory.
     */
    @Test
    public void testGetPropertyValueDirectoryExists() throws IOException {
        File dir = temporaryFolder.newFolder("existingDir");
        assertTrue(dir.isDirectory());

        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setPath(dir.getAbsolutePath());

        String value = definer.getPropertyValue();

        assertEquals("true", value);
    }
}
