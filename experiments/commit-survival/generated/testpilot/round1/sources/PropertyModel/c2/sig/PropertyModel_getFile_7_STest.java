package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_getFile_7_STest {

    @Test
    public void testGetFile() {
        // Create a fresh instance of PropertyModel
        PropertyModel model = new PropertyModel();

        // By default the file property should be null
        assertNull("File should be null before it is set", model.getFile());

        // Set a file value and verify that getFile returns the same value
        String expectedFile = "config/logback-test.xml";
        model.setFile(expectedFile);
        assertEquals("getFile should return the value set via setFile", expectedFile, model.getFile());
    }
}
