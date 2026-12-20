package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class InsertFromJNDIModel_setEnvEntryName_8_SBTest {

    @Test
    public void testSetEnvEntryName() throws Exception {
        // Arrange
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        String expected = "java:comp/env/jdbc/MyDataSource";

        // Act
        model.setEnvEntryName(expected);

        // Assert – use reflection to read the private field
        Field envEntryNameField = InsertFromJNDIModel.class.getDeclaredField("envEntryName");
        envEntryNameField.setAccessible(true);
        Object actual = envEntryNameField.get(model);

        assertEquals("The envEntryName field should be set to the value passed to setEnvEntryName",
                     expected, actual);
    }
}
