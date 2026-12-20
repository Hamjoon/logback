package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SerializeModelModel#getFile()}.
 */
public class SerializeModelModel_getFile_2_STest {

    @Test
    public void testGetFile() throws Exception {
        // Create a fresh instance – the default value should be null.
        SerializeModelModel model = new SerializeModelModel();
        assertNull("File should be null before it is set", model.getFile());

        // Use reflection to inject a value into the private 'file' field.
        Field fileField = SerializeModelModel.class.getDeclaredField("file");
        fileField.setAccessible(true);
        String expected = "myLogFile.log";
        fileField.set(model, expected);

        // Verify that the getter returns the value we injected.
        assertEquals("Getter should return the value set via reflection", expected, model.getFile());
    }
}
