package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test class for {@link SerializeModelModel#getFile()}.
 */
public class SerializeModelModel_getFile_2_SBTest {

    @Test
    public void testGetFile() throws Exception {
        // Arrange: create an instance of SerializeModelModel
        SerializeModelModel model = new SerializeModelModel();

        // Use reflection to set the private 'file' field (the class under test does not expose a setter)
        Field fileField = SerializeModelModel.class.getDeclaredField("file");
        fileField.setAccessible(true);
        String expectedFile = "logs/application.log";
        fileField.set(model, expectedFile);

        // Act: invoke the getter
        String actualFile = model.getFile();

        // Assert: the getter should return the value we set via reflection
        assertEquals("The getFile() method should return the value of the 'file' field.", expectedFile, actualFile);
    }
}
