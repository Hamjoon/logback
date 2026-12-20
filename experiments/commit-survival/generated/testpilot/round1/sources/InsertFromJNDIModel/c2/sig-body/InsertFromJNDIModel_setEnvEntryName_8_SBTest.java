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
        String expected = "java:comp/env/jdbc/MyDS";

        // Act
        model.setEnvEntryName(expected);

        // Assert – use reflection to read the private field
        Field field = InsertFromJNDIModel.class.getDeclaredField("envEntryName");
        field.setAccessible(true);
        Object actual = field.get(model);
        assertEquals("The envEntryName field should be set to the value passed to setEnvEntryName",
                     expected, actual);

        // Additional check: setting to null should store null
        model.setEnvEntryName(null);
        Object actualNull = field.get(model);
        assertNull("The envEntryName field should be null after setting null", actualNull);
    }
}
