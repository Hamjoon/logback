package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class PropertyModel_getFile_7_SBTest {

    @Test
    public void testGetFile() throws Exception {
        // Arrange: create a PropertyModel instance and inject a known value into the private 'file' field
        PropertyModel model = new PropertyModel();
        Field fileField = PropertyModel.class.getDeclaredField("file");
        fileField.setAccessible(true);
        String expectedFile = "testFile.log";
        fileField.set(model, expectedFile);

        // Act: retrieve the file value via the getter
        String actualFile = model.getFile();

        // Assert: the getter should return the value we injected
        assertEquals("The getFile() method should return the value set in the 'file' field",
                     expectedFile, actualFile);
    }
}
