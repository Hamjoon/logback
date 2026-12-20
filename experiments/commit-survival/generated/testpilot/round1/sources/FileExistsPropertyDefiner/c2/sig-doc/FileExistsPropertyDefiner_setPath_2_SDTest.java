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
        File existingFile = File.createTempFile("logback-test-", ".tmp");
        existingFile.deleteOnExit();

        // 2. Instantiate the definer and set the path to the existing file.
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setPath(existingFile.getAbsolutePath());

        // 3. The property value should be "true" because the file exists.
        assertEquals("true", definer.getPropertyValue());

        // 4. Now set the path to a file that does not exist.
        String nonExistingPath = existingFile.getParent() + File.separator + "nonexistent-" + System.nanoTime() + ".tmp";
        definer.setPath(nonExistingPath);

        // 5. The property value should be "false" because the file does not exist.
        assertEquals("false", definer.getPropertyValue());
    }
}
