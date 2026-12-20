package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_getFile_3_SBTest {

    @Test
    public void testGetFile() {
        // Create a fresh IncludeModel instance
        IncludeModel model = new IncludeModel();

        // By default the file property should be null
        assertNull("File should be null before it is set", model.getFile());

        // Set a file path and verify that getFile returns the same value
        String expectedFile = "config/include.xml";
        model.setFile(expectedFile);
        assertEquals("getFile should return the value set via setFile", expectedFile, model.getFile());

        // Change the file path to another value and verify again
        String anotherFile = "another/path.xml";
        model.setFile(anotherFile);
        assertEquals("getFile should reflect the most recent value set", anotherFile, model.getFile());
    }
}
