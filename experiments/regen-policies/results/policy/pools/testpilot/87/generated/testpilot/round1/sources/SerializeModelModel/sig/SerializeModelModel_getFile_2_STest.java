package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class SerializeModelModel_getFile_2_STest {

    @Test
    public void testGetFile() {
        // Arrange: create the model and set a known file name
        SerializeModelModel model = new SerializeModelModel();
        String expectedFile = "logs/app.log";
        model.setFile(expectedFile);

        // Act: retrieve the file name via the getter
        String actualFile = model.getFile();

        // Assert: the getter should return the value that was set
        assertEquals("The getFile() method should return the file name that was set via setFile()", 
                     expectedFile, actualFile);
    }
}
