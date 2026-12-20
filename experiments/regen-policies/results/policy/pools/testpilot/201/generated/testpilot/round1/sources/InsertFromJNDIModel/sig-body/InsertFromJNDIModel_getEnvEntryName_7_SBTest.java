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
        // Arrange: create the model and inject a known value into the private field
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // The field name is taken from the source comment in the original class.
        Field envEntryNameField = InsertFromJNDIModel.class.getDeclaredField("envEntryName");
        envEntryNameField.setAccessible(true);
        String expectedEnvEntryName = "java:comp/env/jdbc/MyDataSource";
        envEntryNameField.set(model, expectedEnvEntryName);

        // Act: retrieve the value via the public getter
        String actualEnvEntryName = model.getEnvEntryName();

        // Assert: the getter should return the value we injected
        assertEquals("The envEntryName returned by getEnvEntryName() should match the injected value.",
                     expectedEnvEntryName, actualEnvEntryName);
    }
}
