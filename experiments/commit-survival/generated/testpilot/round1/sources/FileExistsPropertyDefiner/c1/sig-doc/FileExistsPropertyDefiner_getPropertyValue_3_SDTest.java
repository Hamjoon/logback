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
        File existingFile = File.createTempFile("logback-test", ".tmp");
        // ensure the file really exists
        assertTrue("Temp file should exist", existingFile.exists());

        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setPath(existingFile.getAbsolutePath());

        String valueWhenExists = definer.getPropertyValue();
        assertEquals("true", valueWhenExists);

        // ----- case 2: file does NOT exist -----
        // Build a path that is guaranteed not to exist
        File nonExistingFile = new File(existingFile.getAbsolutePath() + ".doesNotExist");
        assertFalse("File should not exist", nonExistingFile.exists());

        definer.setPath(nonExistingFile.getAbsolutePath());
        String valueWhenMissing = definer.getPropertyValue();
        assertEquals("false", valueWhenMissing);
    }
}
