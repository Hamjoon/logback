package ch.qos.logback.core.property;

import ch.qos.logback.core.property.FileExistsPropertyDefiner;
import org.junit.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

public class FileExistsPropertyDefiner_getPath_1_STest {

    @Test
    public void testGetPath() throws IOException {
        // ----- scenario 1: the file exists -----
        File existingFile = File.createTempFile("logback-test", ".tmp");
        // ensure the file stays on disk for the duration of the test
        existingFile.deleteOnExit();

        FileExistsPropertyDefiner definerWithExistingFile = new FileExistsPropertyDefiner();
        definerWithExistingFile.setFile(existingFile.getAbsolutePath());

        String obtainedPath = definerWithExistingFile.getPath();
        assertEquals("The returned path should be the canonical path of the existing file",
                existingFile.getCanonicalPath(), obtainedPath);

        // ----- scenario 2: the file does NOT exist -----
        File nonExistingFile = new File(existingFile.getParentFile(),
                "nonexistent-" + System.nanoTime() + ".tmp");
        // make absolutely sure it does not exist
        assertFalse("Test setup failure: the file should not exist", nonExistingFile.exists());

        FileExistsPropertyDefiner definerWithMissingFile = new FileExistsPropertyDefiner();
        definerWithMissingFile.setFile(nonExistingFile.getAbsolutePath());

        String missingPath = definerWithMissingFile.getPath();
        assertNull("When the file does not exist, getPath() should return null", missingPath);
    }
}
