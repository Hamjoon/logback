package ch.qos.logback.core.property;

import ch.qos.logback.core.property.FileExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileExistsPropertyDefiner#getPropertyValue()}.
 */
public class FileExistsPropertyDefiner_getPropertyValue_3_SDTest {

    @Test
    public void testGetPropertyValue() throws Exception {
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();

        // 1. When the path points to an existing file the property value must be "true".
        Path existingFile = Files.createTempFile("logback-test", ".tmp");
        definer.setPath(existingFile.toString());
        assertEquals("true", definer.getPropertyValue());

        // 2. After the file is removed the same path must now yield "false".
        Files.deleteIfExists(existingFile);
        definer.setPath(existingFile.toString());
        assertEquals("false", definer.getPropertyValue());

        // 3. A null or empty path should also result in "false".
        definer.setPath(null);
        assertEquals("false", definer.getPropertyValue());

        definer.setPath("");
        assertEquals("false", definer.getPropertyValue());
    }
}
