package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Fixed test for {@link DefineModel#equals(Object)}.
 *
 * The original test used a non‑existent {@code setValue(String)} method.
 * This version sets the {@code value} field via reflection, which works
 * regardless of the actual visibility or existence of a public setter.
 */
public class DefineModel_equals_6_STest {

    /**
     * Helper that injects a value into the {@code value} field of a {@link DefineModel}
     * instance using reflection.
     *
     * @param model the instance whose value should be set
     * @param value the value to assign
     */
    private static void setValue(DefineModel model, String value) {
        try {
            Field f = DefineModel.class.getDeclaredField("value");
            f.setAccessible(true);
            f.set(model, value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to set value via reflection", e);
        }
    }

    @Test
    public void testEquals() {
        // equal objects – same name and value
        DefineModel dm1 = new DefineModel();
        dm1.setName("myName");
        setValue(dm1, "myValue");

        DefineModel dm2 = new DefineModel();
        dm2.setName("myName");
        setValue(dm2, "myValue");

        // reflexive
        assertTrue(dm1.equals(dm1));

        // symmetric
        assertTrue(dm1.equals(dm2));
        assertTrue(dm2.equals(dm1));

        // consistency with hashCode (optional, but good practice)
        assertEquals(dm1.hashCode(), dm2.hashCode());

        // comparison with null – must be false
        assertFalse(dm1.equals(null));

        // comparison with different type – must be false
        assertFalse(dm1.equals("some string"));

        // different value – must be false
        DefineModel dm3 = new DefineModel();
        dm3.setName("myName");
        setValue(dm3, "differentValue");
        assertFalse(dm1.equals(dm3));

        // different name – must be false
        DefineModel dm4 = new DefineModel();
        dm4.setName("differentName");
        setValue(dm4, "myValue");
        assertFalse(dm1.equals(dm4));

        // both name and value differ – must be false
        DefineModel dm5 = new DefineModel();
        dm5.setName("otherName");
        setValue(dm5, "otherValue");
        assertFalse(dm1.equals(dm5));
    }
}
