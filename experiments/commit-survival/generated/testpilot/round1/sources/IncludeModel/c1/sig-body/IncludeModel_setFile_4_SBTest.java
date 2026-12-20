package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IncludeModel_setFile_4_SBTest {

    @Test
    public void testSetFile() {
        // Arrange
        IncludeModel includeModel = new IncludeModel();
        String expectedFile = "config/include.xml";

        // Act
        includeModel.setFile(expectedFile);

        // Assert
        assertEquals("The file property should be set to the supplied value",
                     expectedFile, includeModel.getFile());

        // Additional check: setting to null should clear the value
        includeModel.setFile(null);
        assertNull("The file property should be null after setting null",
                   includeModel.getFile());
    }
}
