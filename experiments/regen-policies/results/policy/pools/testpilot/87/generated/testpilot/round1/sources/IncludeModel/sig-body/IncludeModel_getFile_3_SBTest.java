package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_getFile_3_SBTest {

    @Test
    public void testGetFile() {
        // Scenario 1: default value should be null
        IncludeModel defaultModel = new IncludeModel();
        assertNull("File should be null when not set", defaultModel.getFile());

        // Scenario 2: after setting a value, getFile should return the same value
        IncludeModel model = new IncludeModel();
        String expectedFile = "config/include.xml";
        model.setFile(expectedFile);
        assertEquals("File should match the value set via setFile()", expectedFile, model.getFile());
    }
}
