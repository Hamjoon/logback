package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class SerializeModelModel_getFile_2_STest {

    @Test
    public void testGetFile() {
        // Create an instance of the model
        SerializeModelModel model = new SerializeModelModel();

        // By default the file property should be null
        assertNull("Default file should be null", model.getFile());

        // Set a file name and verify the getter returns the same value
        String expectedFile = "logback-test.xml";
        model.setFile(expectedFile);
        assertEquals("Getter should return the value set via setter", expectedFile, model.getFile());
    }
}
