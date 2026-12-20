package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test for {@link ComponentModel#hashCode()}.
 *
 * The original test used non‑existent setter methods. This version
 * manipulates the internal state via reflection, which works regardless
 * of the public API of {@code ComponentModel}.
 */
public class ComponentModel_hashCode_6_STest {

    @Test
    public void testHashCode() throws Exception {
        // Create two ComponentModel instances with identical state
        ComponentModel cm1 = new ComponentModel();
        setField(cm1, "name", "myComponent");
        setField(cm1, "className", "com.example.MyClass");

        ComponentModel cm2 = new ComponentModel();
        setField(cm2, "name", "myComponent");
        setField(cm2, "className", "com.example.MyClass");

        // Objects that are equal must have the same hash code
        assertEquals("Hash codes should be equal for equal objects",
                cm1.hashCode(), cm2.hashCode());

        // Change a significant field in the second instance
        setField(cm2, "className", "com.example.OtherClass");

        // After the state change, the hash codes should differ (high probability)
        assertNotEquals("Hash codes should differ after state change",
                cm1.hashCode(), cm2.hashCode());
    }

    /**
     * Utility method to set a (possibly private) field via reflection.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the field
     * @param value     the new value for the field
     * @throws Exception if the field cannot be accessed or set
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
