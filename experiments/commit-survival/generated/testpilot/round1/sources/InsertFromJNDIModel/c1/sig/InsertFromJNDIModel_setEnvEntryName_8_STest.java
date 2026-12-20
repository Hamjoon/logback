package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link InsertFromJNDIModel#setEnvEntryName(String)}.
 */
public class InsertFromJNDIModel_setEnvEntryName_8_STest {

    @Test
    public void testSetEnvEntryName() throws Exception {
        // Arrange: create the model instance
        InsertFromJNDIModel model = new InsertFromJNDIModel();

        // Act & Assert: set a non‑null value and verify the internal field
        String firstValue = "myEnvEntry";
        model.setEnvEntryName(firstValue);
        Field field = InsertFromJNDIModel.class.getDeclaredField("envEntryName");
        field.setAccessible(true);
        assertEquals("The envEntryName field should contain the value set via setEnvEntryName",
                     firstValue, field.get(model));

        // Act & Assert: set a null value and verify the field becomes null
        model.setEnvEntryName(null);
        assertNull("The envEntryName field should be null after setting null",
                   field.get(model));
    }
}
