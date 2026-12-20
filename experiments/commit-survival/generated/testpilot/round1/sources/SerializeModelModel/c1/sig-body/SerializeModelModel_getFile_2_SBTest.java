package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SerializeModelModel_getFile_2_SBTest {

    @Test
    public void testGetFile() throws Exception {
        // Create a fresh instance – the default value of 'file' should be null.
        SerializeModelModel model = new SerializeModelModel();
        assertNull("Default file should be null", model.getFile());

        // Use reflection to set the private 'file' field to a known value.
        Field fileField = SerializeModelModel.class.getDeclaredField("file");
        fileField.setAccessible(true);
        String expected = "myLogFile.log";
        fileField.set(model, expected);

        // Verify that the getter returns the value we injected.
        assertEquals("Getter should return the value set via reflection", expected, model.getFile());
    }
}
