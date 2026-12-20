package ch.qos.logback.core.property;

import ch.qos.logback.core.property.FileExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;

public class FileExistsPropertyDefiner_getPropertyValue_3_SBTest {

    @Test
    public void testGetPropertyValue() throws IOException {
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();

        // 1. Null path -> should return null
        definer.setPath(null);
        assertNull("When path is null, getPropertyValue() must return null", definer.getPropertyValue());

        // 2. Empty path -> should return null
        definer.setPath("");
        assertNull("When path is empty, getPropertyValue() must return null", definer.getPropertyValue());

        // 3. Non‑existent file -> should return "false"
        definer.setPath("nonexistent_file_12345.tmp");
        assertEquals("When file does not exist, getPropertyValue() must return \"false\"",
                     "false", definer.getPropertyValue());

        // 4. Existing file -> should return "true"
        Path tempFile = Files.createTempFile("FileExistsPropertyDefinerTest", ".tmp");
        try {
            definer.setPath(tempFile.toAbsolutePath().toString());
            assertEquals("When file exists, getPropertyValue() must return \"true\"",
                         "true", definer.getPropertyValue());
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }
}
