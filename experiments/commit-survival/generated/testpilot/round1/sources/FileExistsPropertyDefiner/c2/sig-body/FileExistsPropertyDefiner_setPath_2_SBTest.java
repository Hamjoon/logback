package ch.qos.logback.core.property;

import ch.qos.logback.core.property.FileExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class FileExistsPropertyDefiner_setPath_2_SBTest {

    @Test
    public void testSetPath() throws Exception {
        // Arrange
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        String expectedPath = "some/virtual/path";

        // Act
        definer.setPath(expectedPath);

        // Use reflection to read the private 'path' field
        Field pathField = FileExistsPropertyDefiner.class.getDeclaredField("path");
        pathField.setAccessible(true);
        Object actualPath = pathField.get(definer);

        // Assert that the field was set correctly
        assertEquals("The path field should be set to the value passed to setPath()", expectedPath, actualPath);

        // Also verify that setting a null value works as expected
        definer.setPath(null);
        Object nullPath = pathField.get(definer);
        assertNull("The path field should be null after calling setPath(null)", nullPath);
    }
}
