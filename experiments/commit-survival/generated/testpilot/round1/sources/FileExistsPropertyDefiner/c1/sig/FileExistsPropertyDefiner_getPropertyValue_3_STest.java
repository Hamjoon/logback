package ch.qos.logback.core.property;

import ch.qos.logback.core.property.FileExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileExistsPropertyDefiner#getPropertyValue()}.
 */
public class FileExistsPropertyDefiner_getPropertyValue_3_STest {

    @Test
    public void testGetPropertyValue() throws IOException {
        // 1. Verify that an existing file yields "true"
        Path tempFile = Files.createTempFile("logback-test-", ".tmp");
        try {
            FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
            definer.setFile(tempFile.toAbsolutePath().toString());

            String resultWhenExists = definer.getPropertyValue();
            assertEquals("true", resultWhenExists);
        } finally {
            // Ensure the temporary file is removed for the next part of the test
            Files.deleteIfExists(tempFile);
        }

        // 2. Verify that a non‑existent file yields "false"
        FileExistsPropertyDefiner definerMissing = new FileExistsPropertyDefiner();
        definerMissing.setFile(tempFile.toAbsolutePath().toString()); // same path, now deleted

        String resultWhenMissing = definerMissing.getPropertyValue();
        assertEquals("false", resultWhenMissing);
    }
}
