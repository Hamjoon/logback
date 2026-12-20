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

        // Act – set a non‑null value
        String expectedPath = "logs/app.log";
        model.setFile(expectedPath);

        // Assert – internal 'file' field should contain the value we set
        Field fileField = PropertyModel.class.getDeclaredField("file");
        fileField.setAccessible(true);
        assertEquals("The file field should be set to the provided path", expectedPath, fileField.get(model));

        // Act – set a null value
        model.setFile(null);

        // Assert – internal 'file' field should now be null
        assertNull("The file field should be null after setting null", fileField.get(model));
    }
}
