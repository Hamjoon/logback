package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link SerializeModelModel#setFile(String)}.
 * The test verifies that the private {@code file} field is correctly
 * updated when the setter is invoked.
 */
public class SerializeModelModel_setFile_3_SBTest {

    @Test
    public void testSetFile() throws Exception {
        // Arrange
        SerializeModelModel model = new SerializeModelModel();
        String expectedFile = "logs/app.log";

        // Act
        model.setFile(expectedFile);

        // Assert – use reflection to read the private field
        Field fileField = SerializeModelModel.class.getDeclaredField("file");
        fileField.setAccessible(true);
        Object actual = fileField.get(model);

        assertEquals("The file field should be set to the value passed to setFile()", 
                     expectedFile, actual);
    }
}
