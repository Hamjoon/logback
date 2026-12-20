package ch.qos.logback.core.property;

import ch.qos.logback.core.property.FileExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link FileExistsPropertyDefiner#setPath(String)}.
 */
public class FileExistsPropertyDefiner_setPath_2_SBDTest {

    @Test
    public void testSetPath() throws Exception {
        // Arrange
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();

        // Act – set a non‑null path
        String expectedPath = "some/imaginary/file.txt";
        definer.setPath(expectedPath);

        // Use reflection to read the private 'path' field
        Field pathField = FileExistsPropertyDefiner.class.getDeclaredField("path");
        pathField.setAccessible(true);
        Object actualPath = pathField.get(definer);

        // Assert – the field should contain the value we set
        assertEquals("The path field should be set to the supplied value", expectedPath, actualPath);

        // Act – set a null path
        definer.setPath(null);
        Object actualNullPath = pathField.get(definer);

        // Assert – the field should now be null
        assertNull("The path field should be null after setting null", actualNullPath);
    }
}
