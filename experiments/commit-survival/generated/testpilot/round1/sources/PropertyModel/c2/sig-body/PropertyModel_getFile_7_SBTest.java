package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_getFile_7_SBTest {

    @Test
    public void testGetFile() {
        // Verify default value is null
        PropertyModel defaultModel = new PropertyModel();
        assertNull("Default file should be null", defaultModel.getFile());

        // Set a file value and verify the getter returns it
        PropertyModel model = new PropertyModel();
        String expectedFile = "logback-test.xml";
        model.setFile(expectedFile);
        assertEquals("Getter should return the value set via setter", expectedFile, model.getFile());
    }
}
