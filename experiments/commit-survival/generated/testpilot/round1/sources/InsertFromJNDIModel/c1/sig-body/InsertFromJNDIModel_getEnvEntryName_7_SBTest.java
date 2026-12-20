package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test class for {@link InsertFromJNDIModel#getEnvEntryName()}.
 */
public class InsertFromJNDIModel_getEnvEntryName_7_SBTest {

    @Test
    public void testGetEnvEntryName() throws Exception {
        // Arrange: create an instance and inject a known value into the private field
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // The field name is known from the source comment: envEntryName
        Field envEntryNameField = InsertFromJNDIModel.class.getDeclaredField("envEntryName");
        envEntryNameField.setAccessible(true);
        String expected = "java:comp/env/jdbc/MyDataSource";
        envEntryNameField.set(model, expected);

        // Act: invoke the getter
        String actual = model.getEnvEntryName();

        // Assert: the getter should return the value we injected
        assertEquals("The envEntryName returned by getEnvEntryName() should match the injected value",
                     expected, actual);
    }
}
