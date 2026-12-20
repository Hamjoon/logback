package ch.qos.logback.core.property;

import ch.qos.logback.core.property.FileExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileExistsPropertyDefiner#getPropertyValue()}.
 * The single test method covers the three relevant branches:
 * <ul>
 *   <li>path is null or empty → returns {@code null}</li>
 *   <li>path points to an existing file → returns {@code "true"}</li>
 *   <li>path points to a non‑existing file → returns {@code "false"}</li>
 * </ul>
 */
public class FileExistsPropertyDefiner_getPropertyValue_3_SBDTest {

    @Test
    public void testGetPropertyValue() throws IOException {
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();

        // 1. Null path → null result
        definer.setPath(null);
        assertNull("When path is null the property value must be null", definer.getPropertyValue());

        // 2. Empty path → null result
        definer.setPath("");
        assertNull("When path is empty the property value must be null", definer.getPropertyValue());

        // 3. Existing file → "true"
        Path tempFile = Files.createTempFile("logback-test-", ".tmp");
        try {
            File file = tempFile.toFile();
            definer.setPath(file.getAbsolutePath());
            assertEquals("When the file exists the property value must be \"true\"",
                    "true", definer.getPropertyValue());
        } finally {
            // Ensure the temporary file is removed for the next step
            Files.deleteIfExists(tempFile);
        }

        // 4. Non‑existing file → "false"
        // Use the same path that has just been deleted
        definer.setPath(tempFile.toAbsolutePath().toString());
        assertEquals("When the file does not exist the property value must be \"false\"",
                "false", definer.getPropertyValue());
    }
}
