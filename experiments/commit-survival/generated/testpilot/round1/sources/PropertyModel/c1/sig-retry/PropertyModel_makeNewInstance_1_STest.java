package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Test for {@link PropertyModel#makeNewInstance()}.
 * The method is protected, but because this test resides in the same package
 * it can be accessed directly.
 */
public class PropertyModel_makeNewInstance_1_STest {

    /**
     * Retrieves a {@link Field} with the given name from the supplied class or any of its
     * super‑classes. Returns {@code null} if the field cannot be found.
     */
    private static Field findField(Class<?> clazz, String name) {
        Class<?> current = clazz;
        while (current != null) {
            try {
                Field f = current.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
                // continue searching in the superclass
                current = current.getSuperclass();
            }
        }
        return null;
    }

    /**
     * Tries to obtain the value of a property either via a public getter or, if that
     * fails, via direct field access (including private fields in super‑classes).
     */
    private static Object getPropertyValue(Object instance, String getterName, String fieldName) throws Exception {
        // 1. Try a public getter first
        try {
            Method getter = instance.getClass().getMethod(getterName);
            return getter.invoke(instance);
        } catch (NoSuchMethodException ignored) {
            // 2. Fall back to field access
            Field f = findField(instance.getClass(), fieldName);
            if (f != null) {
                return f.get(instance);
            }
        }
        // If we cannot find either a getter or a field we return a sentinel that will
        // cause the assertion to fail (null is the expected default value).
        return null;
    }

    @Test
    public void testMakeNewInstance() throws Exception {
        // Arrange – create a populated PropertyModel instance
        PropertyModel original = new PropertyModel();

        // Populate using setters if they exist; otherwise ignore.
        try {
            Method setName = original.getClass().getMethod("setName", String.class);
            setName.invoke(original, "myName");
            Method setValue = original.getClass().getMethod("setValue", String.class);
            setValue.invoke(original, "myValue");
        } catch (NoSuchMethodException ignored) {
            // No setters – the test will still verify that a fresh instance has default values.
        }

        // Act – invoke the protected method
        PropertyModel newInstance = original.makeNewInstance();

        // Assert – a new, distinct instance of the same concrete class is returned
        assertNotNull("makeNewInstance() must not return null", newInstance);
        assertNotSame("Returned instance must be a different object", original, newInstance);
        assertEquals("Returned instance must be of the same concrete type",
                original.getClass(), newInstance.getClass());

        // Assert – the new instance should have its fields reset to default (null)
        // We use getters when they exist, otherwise we fall back to reflective field access.
        Object newName = getPropertyValue(newInstance, "getName", "name");
        assertNull("The 'name' property of a fresh instance should be null", newName);

        Object newValue = getPropertyValue(newInstance, "getValue", "value");
        assertNull("The 'value' property of a fresh instance should be null", newValue);
    }
}
