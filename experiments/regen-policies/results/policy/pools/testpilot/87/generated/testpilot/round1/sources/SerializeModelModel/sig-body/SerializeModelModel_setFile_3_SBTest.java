package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SerializeModelModel#setFile(String)}.
 */
public class SerializeModelModel_setFile_3_SBTest {

    @Test
    public void testSetFile() throws Exception {
        // Arrange
        SerializeModelModel model = new SerializeModelModel();

        // Act
        String expectedPath = "logs/app.log";
        model.setFile(expectedPath);

        // Assert – use reflection to read the private 'file' field
        Field fileField = SerializeModelModel.class.getDeclaredField("file");
        fileField.setAccessible(true);
        Object actual = fileField.get(model);
        assertEquals("The file field should be set to the value passed to setFile()", expectedPath, actual);

        // Additional check: setting to null should store null
        model.setFile(null);
        Object afterNull = fileField.get(model);
        assertNull("The file field should be null after calling setFile(null)", afterNull);
    }
}
