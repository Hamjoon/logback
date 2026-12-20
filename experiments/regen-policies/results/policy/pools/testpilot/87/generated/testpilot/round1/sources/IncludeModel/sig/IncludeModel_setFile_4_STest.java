package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_setFile_4_STest {

    @Test
    public void testSetFile() {
        // Arrange
        IncludeModel includeModel = new IncludeModel();
        String expectedPath = "src/main/resources/logback.xml";

        // Act: set a non‑null file path
        includeModel.setFile(expectedPath);

        // Assert: the getter should return the same value that was set
        assertEquals("The file path should be stored correctly", expectedPath, includeModel.getFile());

        // Act: set a null file path
        includeModel.setFile(null);

        // Assert: the getter should now return null
        assertNull("The file path should be null after setting null", includeModel.getFile());
    }
}
