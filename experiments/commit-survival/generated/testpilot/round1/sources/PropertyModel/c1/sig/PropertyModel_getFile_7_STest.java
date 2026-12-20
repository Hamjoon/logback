package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_getFile_7_STest {

    @Test
    public void testGetFile() {
        // Create a fresh instance – the file attribute should be null by default.
        PropertyModel propertyModel = new PropertyModel();
        assertNull("File should be null when not set", propertyModel.getFile());

        // Set a non‑null file value and verify the getter returns the same value.
        String expectedFile = "/tmp/logback-test.xml";
        propertyModel.setFile(expectedFile);
        assertEquals("Getter should return the value set via setter", expectedFile, propertyModel.getFile());

        // Reset the file attribute to null and verify the getter reflects the change.
        propertyModel.setFile(null);
        assertNull("File should be null after being reset to null", propertyModel.getFile());
    }
}
