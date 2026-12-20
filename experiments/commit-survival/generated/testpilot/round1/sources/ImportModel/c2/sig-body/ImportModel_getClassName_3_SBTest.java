package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ImportModel_getClassName_3_SBTest {

    @Test
    public void testGetClassName() throws Exception {
        // Create an instance using the no‑arg constructor
        ImportModel model = new ImportModel();

        // Use reflection to set the private field 'className'
        Field classNameField = ImportModel.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        classNameField.set(model, "com.example.MyClass");

        // Verify that getClassName returns the value we set
        assertEquals("com.example.MyClass", model.getClassName());

        // Also verify the behaviour when the field is null
        classNameField.set(model, null);
        assertNull(model.getClassName());
    }
}
