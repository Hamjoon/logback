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

        // Assert – use reflection to verify the private field was set correctly
        Field fileField = SerializeModelModel.class.getDeclaredField("file");
        fileField.setAccessible(true);
        Object actualValue = fileField.get(model);

        assertNotNull("The 'file' field should not be null after setFile()", actualValue);
        assertTrue("The 'file' field should be a String", actualValue instanceof String);
        assertEquals("The 'file' field should contain the value passed to setFile()", expectedFile, actualValue);
    }
}
