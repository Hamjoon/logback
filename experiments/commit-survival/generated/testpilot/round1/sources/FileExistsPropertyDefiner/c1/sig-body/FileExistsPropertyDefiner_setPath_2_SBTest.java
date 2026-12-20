package ch.qos.logback.core.property;

import ch.qos.logback.core.property.FileExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.IOException;

public class FileExistsPropertyDefiner_setPath_2_SBTest {

    @Test
    public void testSetPath() throws IOException {
        // Create a temporary file that definitely exists
        File existingFile = File.createTempFile("logback-test", ".tmp");
        existingFile.deleteOnExit();

        // Instantiate the class under test
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();

        // -----------------------------------------------------------------
        // Scenario 1: path points to an existing file → property value "true"
        // -----------------------------------------------------------------
        definer.setPath(existingFile.getAbsolutePath());
        String valueWhenExists = definer.getPropertyValue();
        assertEquals("true", valueWhenExists);

        // -----------------------------------------------------------------
        // Scenario 2: path points to a non‑existent file → property value "false"
        // -----------------------------------------------------------------
        String nonExistentPath = existingFile.getAbsolutePath() + ".doesNotExist";
        definer.setPath(nonExistentPath);
        String valueWhenMissing = definer.getPropertyValue();
        assertEquals("false", valueWhenMissing);
    }
}
