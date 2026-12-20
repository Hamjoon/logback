package ch.qos.logback.core.property;

import ch.qos.logback.core.property.FileExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileExistsPropertyDefiner#getPropertyValue()}.
 */
public class FileExistsPropertyDefiner_getPropertyValue_3_SDTest {

    @Test
    public void testGetPropertyValue() throws Exception {
        // 1. Create a temporary file that definitely exists.
        Path tempFile = Files.createTempFile("logback-test", ".tmp");
        try {
            // Verify that the property definer reports "true" for an existing file.
            FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
            definer.setPath(tempFile.toAbsolutePath().toString());
            String existsResult = definer.getPropertyValue();
            assertEquals("true", existsResult);
        } finally {
            // Delete the temporary file so the next check sees a non‑existent file.
            Files.deleteIfExists(tempFile);
        }

        // 2. With the same definer (same path) now that the file has been removed,
        //    the property definer should report "false".
        FileExistsPropertyDefiner definerAfterDelete = new FileExistsPropertyDefiner();
        definerAfterDelete.setPath(tempFile.toAbsolutePath().toString());
        String notExistsResult = definerAfterDelete.getPropertyValue();
        assertEquals("false", notExistsResult);
    }
}
