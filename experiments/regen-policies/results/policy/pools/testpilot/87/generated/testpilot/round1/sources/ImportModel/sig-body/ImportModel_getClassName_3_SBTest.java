package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link ImportModel#getClassName()}.
 *
 * The test creates an {@link ImportModel} instance, injects a value into the
 * private {@code className} field via reflection and verifies that the getter
 * returns the injected value. It also checks the behaviour when the field is
 * {@code null}.
 */
public class ImportModel_getClassName_3_SBTest {

    @Test
    public void testGetClassName() throws Exception {
        // Arrange: create a fresh instance
        ImportModel model = new ImportModel();

        // Use reflection to set the private field 'className' to a non‑null value
        Field classNameField = ImportModel.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        String expected = "com.example.MyClass";
        classNameField.set(model, expected);

        // Act & Assert: getter should return the value we set
        assertEquals("Getter should return the injected class name", expected, model.getClassName());

        // Now set the field to null and verify the getter returns null
        classNameField.set(model, null);
        assertNull("Getter should return null when className field is null", model.getClassName());
    }
}
