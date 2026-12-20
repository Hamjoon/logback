package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class SerializeModelModel_getFile_2_SBTest {

    @Test
    public void testGetFile() {
        // Arrange: create the model and inject a value for the private 'file' field.
        SerializeModelModel model = new SerializeModelModel();
        try {
            java.lang.reflect.Field fileField = SerializeModelModel.class.getDeclaredField("file");
            fileField.setAccessible(true);
            fileField.set(model, "myLogFile.log");
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to set up test fixture via reflection: " + e);
        }

        // Act: retrieve the file name via the getter.
        String result = model.getFile();

        // Assert: the getter should return the value we injected.
        assertEquals("myLogFile.log", result);
    }
}
