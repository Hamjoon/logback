package ch.qos.logback.core.property;

import ch.qos.logback.core.property.FileExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;

/**
 * Tests for {@link FileExistsPropertyDefiner#setPath(String)}.
 */
public class FileExistsPropertyDefiner_setPath_2_SDTest {

    @Test
    public void testSetPath() throws IOException {
        // 1. Create a temporary file that definitely exists.
        File existingFile = File.createTempFile("logback-test", ".tmp");
        existingFile.deleteOnExit();

        // 2. Initialise the definer and set the path to the existing file.
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setPath(existingFile.getAbsolutePath());

        // 3. Verify that the property value reflects the file's existence.
        assertEquals("true", definer.getPropertyValue());

        // 4. Delete the file so it no longer exists.
        boolean deleted = existingFile.delete();
        // Ensure the file is really gone; if delete() failed, force a check.
        assertTrue("Temporary file should be deleted", deleted || !existingFile.exists());

        // 5. Re‑set the same (now non‑existent) path.
        definer.setPath(existingFile.getAbsolutePath());

        // 6. Verify that the property value now reports false.
        assertEquals("false", definer.getPropertyValue());
    }
}
