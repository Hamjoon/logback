package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;

/**
 * Tests for {@link ComponentModel#toString()}.
 */
public class ComponentModel_toString_5_STest {

    /**
     * Utility that sets a (possibly private) field via reflection.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the field
     * @param value     the value to assign
     */
    private static void setField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException(
                "Unable to set field '" + fieldName + "' on " + target.getClass(), e);
        }
    }

    @Test
    public void testToString() {
        // Arrange: create a ComponentModel and populate a few fields that are known
        // to be reflected in the toString() output.
        ComponentModel component = new ComponentModel();

        // The original test used setters that do not exist in this version of the
        // class.  We therefore set the fields directly via reflection.
        setField(component, "name", "myComponent");
        setField(component, "clazz", "com.example.MyClass");

        // Act: obtain the string representation.
        String result = component.toString();

        // Assert: the result should not be null or empty.
        assertNotNull("toString() must not return null", result);
        assertFalse("toString() must not return an empty string", result.isEmpty());

        // The string should contain the values we set.
        assertThat("toString() should contain the component name",
                result, Matchers.containsString("myComponent"));
        assertThat("toString() should contain the component class name",
                result, Matchers.containsString("com.example.MyClass"));
    }
}
