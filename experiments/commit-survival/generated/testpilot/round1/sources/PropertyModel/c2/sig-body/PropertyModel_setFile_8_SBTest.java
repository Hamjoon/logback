package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class PropertyModel_setFile_8_SBTest {

    @Test
    public void testSetFile() throws Exception {
        // Arrange
        PropertyModel model = new PropertyModel();
        String expectedPath = "logs/app.log";

        // Act: set a non‑null file path
        model.setFile(expectedPath);

        // Assert: the private 'file' field should contain the value we set
        Field fileField = PropertyModel.class.getDeclaredField("file");
        fileField.setAccessible(true);
        Object actualValue = fileField.get(model);
        assertEquals("The file field should be set to the provided path", expectedPath, actualValue);

        // Act: set a null file path
        model.setFile(null);

        // Assert: the private 'file' field should now be null
        assertNull("The file field should be null after setting null", fileField.get(model));
    }
}
