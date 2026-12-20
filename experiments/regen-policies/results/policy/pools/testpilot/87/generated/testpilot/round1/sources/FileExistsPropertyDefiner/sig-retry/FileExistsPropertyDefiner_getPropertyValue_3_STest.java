package ch.qos.logback.core.property;

import ch.qos.logback.core.property.FileExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.lang.reflect.Field;

/**
 * Tests for {@link FileExistsPropertyDefiner#getPropertyValue()}.
 */
public class FileExistsPropertyDefiner_getPropertyValue_3_STest {

    /**
     * Helper that injects a value into the private {@code file} field of
     * {@link FileExistsPropertyDefiner}. The original Logback class does not expose a
     * public {@code setFile(String)} method in the version used for this kata,
     * therefore we resort to reflection.
     */
    private void setFileViaReflection(FileExistsPropertyDefiner definer, String filePath) {
        try {
            Field fileField = FileExistsPropertyDefiner.class.getDeclaredField("file");
            fileField.setAccessible(true);
            fileField.set(definer, filePath);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to set file field via reflection", e);
        }
    }

    @Test
    public void testGetPropertyValue() throws IOException {
        // 1. Create a temporary file – it must exist.
        Path tempFile = Files.createTempFile("logback-test", ".tmp");
        assertTrue(Files.exists(tempFile));

        // 2. Initialise the definer with the existing file path.
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        setFileViaReflection(definer, tempFile.toString());

        // 3. The property value should be the string "true".
        String existsValue = definer.getPropertyValue();
        assertThat("Property value should be \"true\" when the file exists", existsValue,
                Matchers.is("true"));

        // 4. Delete the temporary file so that it no longer exists.
        Files.deleteIfExists(tempFile);
        assertFalse(Files.exists(tempFile));

        // 5. Re‑use the same definer (or set the path again) and verify the result.
        setFileViaReflection(definer, tempFile.toString());
        String notExistsValue = definer.getPropertyValue();
        assertThat("Property value should be \"false\" when the file does not exist", notExistsValue,
                Matchers.is("false"));

        // 6. Finally, verify the behaviour when the required property is not set.
        setFileViaReflection(definer, null);
        String nullValue = definer.getPropertyValue();
        assertNull("When the file property is not set, getPropertyValue() should return null", nullValue);
    }
}
