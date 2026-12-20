package ch.qos.logback.core.property;
import ch.qos.logback.core.PropertyDefinerBase;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class FileExistsPropertyDefinerTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    /**
     * Verify that when the {@code path} property is not set (null),
     * {@link FileExistsPropertyDefiner#getPropertyValue()} returns {@code null}
     * and records an error message.
     */
    @Test
    public void getPropertyValue_returnsNullAndLogsError_whenPathIsNull() {
        // Create a spy so we can verify calls to addError()
        FileExistsPropertyDefiner definer = spy(new FileExistsPropertyDefiner());

        // path is null by default
        assertNull("Path should be null initially", definer.getPath());

        String value = definer.getPropertyValue();

        assertNull("Property value must be null when path is not set", value);
        verify(definer, times(1)).addError("The \"path\" property must be set.");
    }

    /**
     * Verify that an empty string for {@code path} is treated the same as a null value.
     */
    @Test
    public void getPropertyValue_returnsNullAndLogsError_whenPathIsEmpty() {
        FileExistsPropertyDefiner definer = spy(new FileExistsPropertyDefiner());
        definer.setPath("");

        assertEquals("Path should be empty string", "", definer.getPath());

        String value = definer.getPropertyValue();

        assertNull("Property value must be null when path is empty", value);
        verify(definer, times(1)).addError("The \"path\" property must be set.");
    }

    /**
     * When the file denoted by {@code path} exists, the property value must be the string "true".
     */
    @Test
    public void getPropertyValue_returnsTrue_whenFileExists() throws IOException {
        // Create a temporary file that definitely exists
        File tempFile = folder.newFile("existing.txt");
        assertTrue("Temp file should exist", tempFile.exists());

        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setPath(tempFile.getAbsolutePath());

        String value = definer.getPropertyValue();

        assertThat("Existing file should yield \"true\"", value, is("true"));
    }

    /**
     * When the file denoted by {@code path} does not exist, the property value must be the string "false".
     */
    @Test
    public void getPropertyValue_returnsFalse_whenFileDoesNotExist() throws IOException {
        // Create a file, delete it, then use its name as a non‑existent path
        File tempFile = folder.newFile("toBeDeleted.txt");
        assertTrue(tempFile.delete());
        assertFalse("File must not exist", tempFile.exists());

        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setPath(tempFile.getAbsolutePath());

        String value = definer.getPropertyValue();

        assertThat("Non‑existent file should yield \"false\"", value, is("false"));
    }

    /**
     * Simple getter/setter sanity check for the {@code path} property.
     */
    @Test
    public void getAndSetPath_workCorrectly() {
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        String testPath = "/some/fake/path.txt";

        definer.setPath(testPath);
        assertEquals("Getter should return the value set by setter", testPath, definer.getPath());
    }

    /**
     * Verify that whitespace‑only strings are **not** considered empty by {@link OptionHelper},
     * therefore the class will attempt to check the file system.
     */
    @Test
    public void getPropertyValue_treatsWhitespacePathAsNonEmpty() {
        FileExistsPropertyDefiner definer = spy(new FileExistsPropertyDefiner());
        definer.setPath("   "); // three spaces

        // The file "   " will not exist, so we expect "false"
        String value = definer.getPropertyValue();

        assertThat(value, is("false"));
        // No error should be logged because the path is not null/empty
        verify(definer, never()).addError(anyString());
    }

    /**
     * Ensure that the protected static helper {@code booleanAsStr} converts booleans
     * to the expected string representations.
     */
    @Test
    public void booleanAsStr_convertsCorrectly() throws Exception {
        // Access the protected static method via reflection
        java.lang.reflect.Method m = PropertyDefinerBase.class.getDeclaredMethod("booleanAsStr", boolean.class);
        m.setAccessible(true);

        String trueStr = (String) m.invoke(null, true);
        String falseStr = (String) m.invoke(null, false);

        assertEquals("true", trueStr);
        assertEquals("false", falseStr);
    }
}
