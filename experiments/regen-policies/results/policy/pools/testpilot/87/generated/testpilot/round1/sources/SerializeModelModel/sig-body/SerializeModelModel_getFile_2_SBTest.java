package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link SerializeModelModel#getFile()}.
 *
 * The test creates an instance of {@code SerializeModelModel},
 * injects a value into the private {@code file} field via reflection,
 * and verifies that the getter returns the injected value.
 */
public class SerializeModelModel_getFile_2_SBTest {

    @Test
    public void testGetFile() throws Exception {
        // Arrange: create the model instance
        SerializeModelModel model = new SerializeModelModel();

        // Use reflection to set the private 'file' field to a known value
        String expectedFile = "logs/application.log";
        Field fileField = SerializeModelModel.class.getDeclaredField("file");
        fileField.setAccessible(true);
        fileField.set(model, expectedFile);

        // Act: retrieve the value via the getter
        String actualFile = model.getFile();

        // Assert: the getter should return the value we set
        assertEquals("The getFile() method should return the value assigned to the 'file' field.",
                     expectedFile, actualFile);
    }
}
