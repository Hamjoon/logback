package ch.qos.logback.core.model;

import ch.qos.logback.core.model.IncludeModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test class for {@link IncludeModel#setFile(String)}.
 */
public class IncludeModel_setFile_4_STest {

    @Test
    public void testSetFile() throws Exception {
        // Arrange
        IncludeModel includeModel = new IncludeModel();
        String expectedFile = "config/include.xml";

        // Act
        includeModel.setFile(expectedFile);

        // Assert
        // Prefer the public getter if it exists; otherwise fall back to reflection.
        try {
            // If a public getter is present, use it.
            assertEquals("Getter should return the value set via setFile",
                    expectedFile, includeModel.getFile());
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // No public getter – inspect the private field directly.
            Field fileField = IncludeModel.class.getDeclaredField("file");
            fileField.setAccessible(true);
            Object actual = fileField.get(includeModel);
            assertEquals("Private field 'file' should contain the value set via setFile",
                    expectedFile, actual);
        }
    }
}
