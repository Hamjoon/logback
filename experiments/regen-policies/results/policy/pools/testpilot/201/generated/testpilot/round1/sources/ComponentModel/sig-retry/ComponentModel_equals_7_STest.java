package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Fixed test for {@link ComponentModel#equals(Object)}.
 * <p>
 * The original test used non‑existent mutator methods (setName, setClassName).
 * This version sets the internal state via reflection, which works with any
 * version of {@code ComponentModel} that contains the private fields
 * {@code name} and {@code className}.
 */
public class ComponentModel_equals_7_STest {

    /**
     * Helper that sets a private field on a {@link ComponentModel} instance.
     *
     * @param target    the component model instance
     * @param fieldName the name of the private field to modify
     * @param value     the value to assign
     * @throws Exception if reflection fails
     */
    private static void setPrivateField(ComponentModel target, String fieldName, String value) throws Exception {
        Field f = ComponentModel.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    public void testEquals() throws Exception {
        // Reflexivity
        ComponentModel cm = new ComponentModel();
        assertTrue("Object must be equal to itself", cm.equals(cm));

        // Null comparison
        assertFalse("Object must not be equal to null", cm.equals(null));

        // Different class comparison
        assertFalse("Object must not be equal to an instance of another class", cm.equals("some string"));

        // Two distinct instances with identical state should be equal
        ComponentModel cm1 = new ComponentModel();
        setPrivateField(cm1, "name", "myComponent");
        setPrivateField(cm1, "className", "com.example.MyComponent");

        ComponentModel cm2 = new ComponentModel();
        setPrivateField(cm2, "name", "myComponent");
        setPrivateField(cm2, "className", "com.example.MyComponent");

        assertTrue("Instances with identical state must be equal (symmetry)", cm1.equals(cm2));
        assertTrue("Symmetric equality must hold", cm2.equals(cm1));

        // Changing a significant field must break equality
        ComponentModel cm3 = new ComponentModel();
        setPrivateField(cm3, "name", "myComponent");
        setPrivateField(cm3, "className", "com.example.OtherComponent");

        assertFalse("Instances differing in className must not be equal", cm1.equals(cm3));
        assertFalse("Symmetric inequality must hold", cm3.equals(cm1));
    }
}
