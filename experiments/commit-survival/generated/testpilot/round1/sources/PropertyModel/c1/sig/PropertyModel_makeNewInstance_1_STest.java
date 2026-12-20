package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test for {@link PropertyModel#makeNewInstance()}.
 * The method is protected, but because this test resides in the same package
 * it can be accessed directly.
 */
public class PropertyModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() throws Exception {
        // Arrange – create a populated PropertyModel instance
        PropertyModel original = new PropertyModel();
        // The concrete PropertyModel class provides setters for its properties.
        // If they are not present, the reflection part will still verify the state.
        try {
            original.getClass().getMethod("setName", String.class).invoke(original, "myName");
            original.getClass().getMethod("setValue", String.class).invoke(original, "myValue");
        } catch (NoSuchMethodException ignored) {
            // If the setters do not exist we simply continue; the test will still
            // verify that a brand‑new instance is created with default field values.
        }

        // Act – invoke the protected method
        PropertyModel newInstance = original.makeNewInstance();

        // Assert – a new, distinct instance of the same concrete class is returned
        assertNotNull("makeNewInstance() must not return null", newInstance);
        assertNotSame("Returned instance must be a different object", original, newInstance);
        assertEquals("Returned instance must be of the same concrete type",
                original.getClass(), newInstance.getClass());

        // Assert – the new instance should have its fields reset to default (null)
        // Use reflection to avoid depending on the presence of getters.
        Field nameField = PropertyModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        assertNull("The 'name' field of a fresh instance should be null",
                nameField.get(newInstance));

        Field valueField = PropertyModel.class.getDeclaredField("value");
        valueField.setAccessible(true);
        assertNull("The 'value' field of a fresh instance should be null",
                valueField.get(newInstance));
    }
}
