package ch.qos.logback.core.property;

import ch.qos.logback.core.property.FileExistsPropertyDefiner;
import org.junit.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.assertEquals;

public class FileExistsPropertyDefiner_getPropertyValue_3_STest {

    @Test
    public void testGetPropertyValue() throws Exception {
        // 1. Create a temporary file that definitely exists.
        Path existingFile = Files.createTempFile("logback-test", ".tmp");
        try {
            // Configure the definer to point to the existing file.
            FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
            definer.setPath(existingFile.toString());

            // The property value should be the string "true".
            String valueWhenExists = definer.getPropertyValue();
            assertEquals("true", valueWhenExists);
        } finally {
            // Ensure the temporary file is removed for the next part of the test.
            Files.deleteIfExists(existingFile);
        }

        // 2. Now point the definer to the same location, which no longer exists.
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setPath(existingFile.toString());

        // The property value should be the string "false".
        String valueWhenMissing = definer.getPropertyValue();
        assertEquals("false", valueWhenMissing);
    }
}
