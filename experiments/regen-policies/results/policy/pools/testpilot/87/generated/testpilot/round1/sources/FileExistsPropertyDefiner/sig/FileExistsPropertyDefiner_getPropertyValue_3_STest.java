package ch.qos.logback.core.property;

import ch.qos.logback.core.property.FileExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileExistsPropertyDefiner#getPropertyValue()}.
 */
public class FileExistsPropertyDefiner_getPropertyValue_3_STest {

    @Test
    public void testGetPropertyValue() throws IOException {
        // 1. Create a temporary file – it must exist.
        Path tempFile = Files.createTempFile("logback-test", ".tmp");
        // Ensure the file really exists (createTempFile already does this).
        assertTrue(Files.exists(tempFile));

        // 2. Initialise the definer with the existing file path.
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        // The property name used by Logback is "file".
        definer.setFile(tempFile.toString());

        // 3. The property value should be the string "true".
        String existsValue = definer.getPropertyValue();
        assertThat("Property value should be \"true\" when the file exists", existsValue,
                Matchers.is("true"));

        // 4. Delete the temporary file so that it no longer exists.
        Files.deleteIfExists(tempFile);
        assertFalse(Files.exists(tempFile));

        // 5. Re‑use the same definer (or set the path again) and verify the result.
        definer.setFile(tempFile.toString());
        String notExistsValue = definer.getPropertyValue();
        assertThat("Property value should be \"false\" when the file does not exist", notExistsValue,
                Matchers.is("false"));

        // 6. Finally, verify the behaviour when the required property is not set.
        definer.setFile(null);
        String nullValue = definer.getPropertyValue();
        assertNull("When the file property is not set, getPropertyValue() should return null", nullValue);
    }
}
