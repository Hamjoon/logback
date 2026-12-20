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

        // Act & Assert 1: set a normal file name
        String fileName = "logs/app.log";
        model.setFile(fileName);

        // Use reflection to read the private 'file' field
        Field fileField = SerializeModelModel.class.getDeclaredField("file");
        fileField.setAccessible(true);
        Object actualValue = fileField.get(model);
        assertEquals("The file field should be set to the provided value", fileName, actualValue);

        // Act & Assert 2: set to null and verify the field becomes null
        model.setFile(null);
        Object nullValue = fileField.get(model);
        assertNull("The file field should be null after setting null", nullValue);
    }
}
