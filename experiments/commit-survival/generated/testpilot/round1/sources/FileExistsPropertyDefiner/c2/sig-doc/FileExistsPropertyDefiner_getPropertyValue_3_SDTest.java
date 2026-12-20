package ch.qos.logback.core.property;

import ch.qos.logback.core.property.FileExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.io.IOException;

/**
 * Tests for {@link FileExistsPropertyDefiner#getPropertyValue()}.
 */
public class FileExistsPropertyDefiner_getPropertyValue_3_SDTest {

    @Test
    public void testGetPropertyValue() throws IOException {
        // ----- case 1: file exists -----
        File existingFile = File.createTempFile("logback-test-", ".tmp");
        // make sure the file really exists
        assertTrue("Temp file should exist", existingFile.exists());

        FileExistsPropertyDefiner definerExists = new FileExistsPropertyDefiner();
        definerExists.setPath(existingFile.getAbsolutePath());
        // start() validates the configuration; it is part of the normal lifecycle
        definerExists.start();

        assertEquals("true", definerExists.getPropertyValue());

        // clean up the temporary file
        assertTrue("Temp file should be deletable", existingFile.delete());

        // ----- case 2: file does NOT exist -----
        // Build a path that is guaranteed not to exist
        File nonExistingFile = new File(existingFile.getParentFile(),
                "nonexistent-" + System.nanoTime() + ".tmp");
        assertFalse("File must not exist before the test", nonExistingFile.exists());

        FileExistsPropertyDefiner definerMissing = new FileExistsPropertyDefiner();
        definerMissing.setPath(nonExistingFile.getAbsolutePath());
        definerMissing.start();

        assertEquals("false", definerMissing.getPropertyValue());
    }
}
