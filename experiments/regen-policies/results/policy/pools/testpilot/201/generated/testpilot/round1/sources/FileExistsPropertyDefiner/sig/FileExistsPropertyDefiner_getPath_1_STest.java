package ch.qos.logback.core.property;

import ch.qos.logback.core.property.FileExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;

/**
 * Tests for {@link FileExistsPropertyDefiner#getPath()}.
 */
public class FileExistsPropertyDefiner_getPath_1_STest {

    @Test
    public void testGetPath() throws IOException {
        // ----- scenario 1: file exists -----
        // create a temporary file that definitely exists
        File existingFile = File.createTempFile("logback-test-", ".tmp");
        existingFile.deleteOnExit(); // ensure cleanup

        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setPath(existingFile.getAbsolutePath());

        // the method should return the same absolute path
        String resultPath = definer.getPath();
        assertNotNull("Path should be returned for an existing file", resultPath);
        assertEquals("Returned path must match the set path", existingFile.getAbsolutePath(), resultPath);

        // ----- scenario 2: file does NOT exist -----
        // delete the temporary file so it no longer exists
        assertTrue("Failed to delete temporary file", existingFile.delete());

        // reuse the same definer instance (or create a new one) with the now‑non‑existent path
        definer.setPath(existingFile.getAbsolutePath());

        // the method should return null when the file cannot be found
        String missingResult = definer.getPath();
        assertNull("Path should be null for a non‑existent file", missingResult);
    }
}
