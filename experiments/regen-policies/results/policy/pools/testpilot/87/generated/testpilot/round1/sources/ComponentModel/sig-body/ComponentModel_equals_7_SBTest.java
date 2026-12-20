package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ComponentModel_equals_7_SBTest {

    @Test
    public void testEquals() throws Exception {
        // Create two instances with the same className
        ComponentModel a = new ComponentModel();
        ComponentModel b = new ComponentModel();

        // Set the private field 'className' via reflection
        Field classNameField = ComponentModel.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        classNameField.set(a, "com.example.Foo");
        classNameField.set(b, "com.example.Foo");

        // If the superclass defines a 'name' field (common in Logback models), set it to the same value
        try {
            Field nameField = ComponentModel.class.getSuperclass().getDeclaredField("name");
            nameField.setAccessible(true);
            nameField.set(a, "myName");
            nameField.set(b, "myName");
        } catch (NoSuchFieldException ignored) {
            // No 'name' field – nothing to do
        }

        // Reflexive
        assertTrue("Object should be equal to itself", a.equals(a));

        // Symmetric and logical equality
        assertTrue("Objects with same className (and same super state) should be equal", a.equals(b));
        assertTrue("Symmetry: b should equal a", b.equals(a));

        // Inequality when className differs
        ComponentModel c = new ComponentModel();
        classNameField.set(c, "com.example.Bar");
        try {
            Field nameField = ComponentModel.class.getSuperclass().getDeclaredField("name");
            nameField.setAccessible(true);
            nameField.set(c, "myName");
        } catch (NoSuchFieldException ignored) {
        }
        assertFalse("Objects with different className should not be equal", a.equals(c));

        // Inequality with null
        assertFalse("Object should not be equal to null", a.equals(null));

        // Inequality with an object of a different type
        assertFalse("Object should not be equal to an instance of another class", a.equals("some string"));
    }
}
