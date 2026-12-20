package ch.qos.logback.core.property;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileExistsPropertyDefiner#getPropertyValue()}.
 */
public class FileExistsPropertyDefiner_getPropertyValue_3_SBDTest {

    @Test
    public void testGetPropertyValue() throws IOException {
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();

        // 1. Null path -> should log an error and return null
        definer.setPath(null);
        assertNull("When path is null, getPropertyValue() must return null", definer.getPropertyValue());

        // 2. Empty path -> should log an error and return null
        definer.setPath("");
        assertNull("When path is empty, getPropertyValue() must return null", definer.getPropertyValue());

        // 3. Existing file -> should return "true"
        Path tempFile = Files.createTempFile("logback-test-", ".tmp");
        try {
            File file = tempFile.toFile();
            definer.setPath(file.getAbsolutePath());
            assertEquals("When file exists, getPropertyValue() must return \"true\"",
                    "true", definer.getPropertyValue());
        } finally {
            // Ensure the temporary file is deleted before the next check
            Files.deleteIfExists(tempFile);
        }

        // 4. Non‑existing file -> should return "false"
        // At this point the file has been deleted, reuse the same path
        definer.setPath(tempFile.toAbsolutePath().toString());
        assertEquals("When file does not exist, getPropertyValue() must return \"false\"",
                "false", definer.getPropertyValue());
    }
}
