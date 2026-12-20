package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_getFile_3_STest {

    @Test
    public void testGetFile() {
        // Create a fresh IncludeModel instance
        IncludeModel includeModel = new IncludeModel();

        // By default, no file should be set
        assertNull("File should be null before being set", includeModel.getFile());

        // Define a sample file path and set it
        String expectedFile = "src/main/resources/logback-test.xml";
        includeModel.setFile(expectedFile);

        // Verify that getFile returns the value that was set
        assertEquals("getFile should return the value set via setFile", expectedFile, includeModel.getFile());
    }
}
