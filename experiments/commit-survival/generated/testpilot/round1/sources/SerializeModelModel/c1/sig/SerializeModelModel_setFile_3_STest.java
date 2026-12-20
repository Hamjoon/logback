package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SerializeModelModel_setFile_3_STest {

    @Test
    public void testSetFile() {
        // Arrange: create a fresh model instance
        SerializeModelModel model = new SerializeModelModel();

        // Act & Assert: set a non‑null file name and verify it is stored
        String filePath = "target/logs/app.log";
        model.setFile(filePath);
        assertEquals("The file path should be stored exactly as set", filePath, model.getFile());

        // Act & Assert: set the file name to null and verify the property is cleared
        model.setFile(null);
        assertNull("The file path should be null after setting null", model.getFile());
    }
}
