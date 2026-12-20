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
        // Create a fresh instance
        SerializeModelModel model = new SerializeModelModel();

        // By default the file property should be null
        assertNull("File should be null before any assignment", model.getFile());

        // Use reflection to set the private 'file' field (in case there is no public setter)
        Field fileField = SerializeModelModel.class.getDeclaredField("file");
        fileField.setAccessible(true);
        String expectedFile = "logs/app.log";
        fileField.set(model, expectedFile);

        // Verify that getFile returns the value we injected
        assertEquals("getFile should return the value set via reflection", expectedFile, model.getFile());

        // Change the value again to ensure the getter reflects updates
        String anotherFile = "logs/another.log";
        fileField.set(model, anotherFile);
        assertEquals("getFile should reflect the updated field value", anotherFile, model.getFile());
    }
}
