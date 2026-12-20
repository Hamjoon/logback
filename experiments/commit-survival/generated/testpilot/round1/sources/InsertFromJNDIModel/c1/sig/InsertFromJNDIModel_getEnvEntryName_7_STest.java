package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link InsertFromJNDIModel#getEnvEntryName()}.
 */
public class InsertFromJNDIModel_getEnvEntryName_7_STest {

    @Test
    public void testGetEnvEntryName() throws Exception {
        // Create a fresh instance – the default value should be null.
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        assertNull("Default envEntryName should be null", model.getEnvEntryName());

        // Use reflection to inject a value into the private field (in case there is no public setter).
        String expected = "java:comp/env/jdbc/MyDataSource";
        Field envEntryNameField = InsertFromJNDIModel.class.getDeclaredField("envEntryName");
        envEntryNameField.setAccessible(true);
        envEntryNameField.set(model, expected);

        // Verify that the getter returns the value we injected.
        assertEquals("Getter should return the injected envEntryName", expected, model.getEnvEntryName());
    }
}
