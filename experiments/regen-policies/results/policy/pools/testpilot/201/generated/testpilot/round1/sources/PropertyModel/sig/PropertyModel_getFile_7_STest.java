package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_getFile_7_STest {

    @Test
    public void testGetFile() {
        // Create a fresh PropertyModel instance
        PropertyModel propertyModel = new PropertyModel();

        // By default, no file should be associated
        assertNull("File should be null before it is set", propertyModel.getFile());

        // Define a sample file path and set it
        String expectedFile = "config/settings.xml";
        propertyModel.setFile(expectedFile);

        // Verify that getFile returns the value that was set
        assertEquals("getFile should return the value set via setFile", expectedFile, propertyModel.getFile());
    }
}
