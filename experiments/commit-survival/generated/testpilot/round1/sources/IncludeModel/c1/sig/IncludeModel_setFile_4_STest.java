package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_setFile_4_STest {

    @Test
    public void testSetFile() {
        // Arrange: create a fresh IncludeModel instance
        IncludeModel includeModel = new IncludeModel();

        // Act & Assert: set a non‑null file name and verify it is stored correctly
        String firstFile = "config/include1.xml";
        includeModel.setFile(firstFile);
        assertEquals("The file name should be stored exactly as set", firstFile, includeModel.getFile());

        // Act & Assert: change the file name and verify the new value overwrites the old one
        String secondFile = "config/include2.xml";
        includeModel.setFile(secondFile);
        assertEquals("The file name should be updated to the new value", secondFile, includeModel.getFile());

        // Act & Assert: set the file name to null and verify the getter returns null
        includeModel.setFile(null);
        assertNull("Setting the file to null should result in a null getter", includeModel.getFile());
    }
}
