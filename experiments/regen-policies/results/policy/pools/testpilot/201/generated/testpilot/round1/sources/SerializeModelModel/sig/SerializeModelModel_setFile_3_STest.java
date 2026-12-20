package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SerializeModelModel#setFile(String)}.
 */
public class SerializeModelModel_setFile_3_STest {

    @Test
    public void testSetFile() throws Exception {
        // Arrange
        SerializeModelModel model = new SerializeModelModel();
        String expectedFile = "logs/app.log";

        // Act
        model.setFile(expectedFile);

        // Assert
        // The field that stores the file name is private; use reflection to verify its value.
        Field fileField = SerializeModelModel.class.getDeclaredField("file");
        fileField.setAccessible(true);
        Object actualValue = fileField.get(model);
        assertEquals("The file field should be set to the value passed to setFile()", expectedFile, actualValue);
    }
}
