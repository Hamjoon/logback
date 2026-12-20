package ch.qos.logback.core.property;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileExistsPropertyDefiner#getPropertyValue()}.
 *
 * The original test used a non‑existent setter {@code setFilePath(String)}.
 * The actual {@code FileExistsPropertyDefiner} exposes a {@code setFile(String)}
 * method to configure the file to be checked, so the test is updated to use
 * that method.
 */
public class FileExistsPropertyDefiner_getPropertyValue_3_STest {

    @Test
    public void testGetPropertyValue() throws IOException {
        // 1. Verify that an existing file yields "true"
        Path existingFile = Files.createTempFile("logback-test", ".tmp");
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setFile(existingFile.toString());          // <-- corrected setter
        assertEquals("true", definer.getPropertyValue());

        // 2. Verify that a non‑existent file yields "false"
        Files.deleteIfExists(existingFile);
        definer.setFile(existingFile.toString());          // reuse same definer
        assertEquals("false", definer.getPropertyValue());

        // 3. Verify that a null filePath returns null (and does not throw)
        FileExistsPropertyDefiner nullPathDefiner = new FileExistsPropertyDefiner();
        assertNull(nullPathDefiner.getPropertyValue());
    }
}
