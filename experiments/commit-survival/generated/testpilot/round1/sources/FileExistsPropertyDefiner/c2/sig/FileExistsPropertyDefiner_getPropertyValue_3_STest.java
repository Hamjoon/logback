package ch.qos.logback.core.property;

import ch.qos.logback.core.property.FileExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;

public class FileExistsPropertyDefiner_getPropertyValue_3_STest {

    @Test
    public void testGetPropertyValue() throws IOException {
        // 1. Verify that an existing file yields "true"
        Path existingFile = Files.createTempFile("logback-test", ".tmp");
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setFilePath(existingFile.toString());
        assertEquals("true", definer.getPropertyValue());

        // 2. Verify that a non‑existent file yields "false"
        Files.deleteIfExists(existingFile);
        definer.setFilePath(existingFile.toString());
        assertEquals("false", definer.getPropertyValue());

        // 3. Verify that a null filePath returns null (and does not throw)
        FileExistsPropertyDefiner nullPathDefiner = new FileExistsPropertyDefiner();
        assertNull(nullPathDefiner.getPropertyValue());
    }
}
