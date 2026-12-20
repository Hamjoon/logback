package ch.qos.logback.core.property;

import ch.qos.logback.core.property.FileExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link FileExistsPropertyDefiner#setPath(String)}.
 */
public class FileExistsPropertyDefiner_setPath_2_SBTest {

    @Test
    public void testSetPath() throws Exception {
        // Arrange
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        String expectedPath = "/tmp/some-nonexistent-file-" + System.nanoTime();

        // Act
        definer.setPath(expectedPath);

        // Use reflection to read the private 'path' field
        Field pathField = FileExistsPropertyDefiner.class.getDeclaredField("path");
        pathField.setAccessible(true);
        String actualPath = (String) pathField.get(definer);

        // Assert
        assertEquals("The path field should be set to the value passed to setPath()", expectedPath, actualPath);
    }
}
