package ch.qos.logback.core.property;

import ch.qos.logback.core.property.FileExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileExistsPropertyDefiner#setPath(String)}.
 */
public class FileExistsPropertyDefiner_setPath_2_STest {

    @Test
    public void testSetPath() throws Exception {
        // 1. Create a temporary file that definitely exists.
        Path tempFilePath = Files.createTempFile("logback-test-", ".tmp");
        File tempFile = tempFilePath.toFile();
        assertTrue("Temp file should exist", tempFile.exists());

        // 2. Instantiate the definer and set the path to the existing file.
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setPath(tempFile.getAbsolutePath());

        // 3. The property value should be "true" because the file exists.
        assertEquals("true", definer.getPropertyValue());

        // 4. Delete the temporary file so the path now points to a non‑existent file.
        boolean deleted = tempFile.delete();
        assertTrue("Temp file should be deleted", deleted);
        assertFalse("Temp file should no longer exist", tempFile.exists());

        // 5. Set the same (now non‑existent) path again.
        definer.setPath(tempFile.getAbsolutePath());

        // 6. The property value should now be "false".
        assertEquals("false", definer.getPropertyValue());
    }
}
