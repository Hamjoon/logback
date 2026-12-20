package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_getFile_7_SBTest {

    @Test
    public void testGetFile() {
        // Arrange: create a PropertyModel and set its file attribute
        PropertyModel propertyModel = new PropertyModel();
        String expectedFile = "config/logback.xml";
        propertyModel.setFile(expectedFile);

        // Act: retrieve the file value via the getter
        String actualFile = propertyModel.getFile();

        // Assert: the getter should return the value that was set
        assertEquals("The getFile() method should return the value set by setFile()", 
                     expectedFile, actualFile);
    }
}
