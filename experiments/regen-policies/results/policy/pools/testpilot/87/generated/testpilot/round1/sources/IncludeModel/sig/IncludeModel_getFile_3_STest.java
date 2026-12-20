package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_getFile_3_STest {

    @Test
    public void testGetFile() {
        // Create a fresh IncludeModel instance
        IncludeModel model = new IncludeModel();

        // By default the file attribute should be null
        assertNull("Expected file to be null before it is set", model.getFile());

        // Define a sample file path and set it on the model
        String expectedFile = "src/main/resources/logback.xml";
        model.setFile(expectedFile);

        // Verify that getFile returns the value that was set
        assertEquals("getFile() should return the value set via setFile()", expectedFile, model.getFile());
    }
}
