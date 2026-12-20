package ch.qos.logback.core.property;

import ch.qos.logback.core.property.FileExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;

public class FileExistsPropertyDefiner_getPath_1_STest {

    @Test
    public void testGetPath() throws IOException {
        // ----- scenario 1: file exists -----
        File existingFile = File.createTempFile("logback-test", ".tmp");
        // ensure the file really exists on disk
        assertTrue("Temp file should exist", existingFile.exists());

        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setFile(existingFile.getAbsolutePath());

        String path = definer.getPath();
        // getPath should return the absolute path of the existing file
        assertEquals("Returned path must match the file's absolute path",
                     existingFile.getAbsolutePath(), path);

        // ----- scenario 2: file does NOT exist -----
        File nonExistingFile = new File(existingFile.getParentFile(),
                                        "nonexistent-" + System.nanoTime() + ".tmp");
        // sanity check that the file really does not exist
        assertFalse("File must not exist for this part of the test", nonExistingFile.exists());

        definer.setFile(nonExistingFile.getPath());
        String missingPath = definer.getPath();
        // getPath should return null when the file cannot be found
        assertNull("Returned path must be null for a non‑existent file", missingPath);
    }
}
