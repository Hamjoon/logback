package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests for {@link SerializeModelModel#equals(Object)}.
 */
public class SerializeModelModel_equals_4_STest {

    @Test
    public void testEquals() throws Exception {
        // Reflexivity
        SerializeModelModel a = new SerializeModelModel();
        assertTrue("Object must be equal to itself", a.equals(a));

        // Null comparison
        assertFalse("Object must not be equal to null", a.equals(null));

        // Different type comparison
        assertFalse("Object must not be equal to an instance of another class", a.equals("some string"));

        // Two default‑constructed instances should be equal (all fields are null / default)
        SerializeModelModel b = new SerializeModelModel();
        assertEquals("Two default instances should be equal", a, b);
        assertEquals("Symmetry check", b, a);
        assertEquals("Hash codes must match for equal objects", a.hashCode(), b.hashCode());

        // Find a mutable (non‑static, non‑final) field to modify
        Field targetField = null;
        for (Field f : SerializeModelModel.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())) {
                continue; // skip static fields (e.g., serialVersionUID)
            }
            if (Modifier.isFinal(f.getModifiers())) {
                continue; // skip final fields
            }
            targetField = f;
            break;
        }

        // If there is no mutable field we cannot change state; the test ends here.
        if (targetField == null) {
            return;
        }

        targetField.setAccessible(true);
        Object sampleValue = sampleValueForType(targetField.getType());

        // Only set the field if we can produce a non‑null sample value; otherwise skip.
        if (sampleValue != null) {
            targetField.set(a, sampleValue);
            assertNotEquals("Objects must differ after a field change", a, b);
        }
    }

    /**
     * Provides a simple non‑null sample value for a given type.
     * Returns {@code null} for types we cannot sensibly instantiate.
     */
    private Object sampleValueForType(Class<?> type) {
        if (type == String.class) {
            return "sample";
        }
        if (type == int.class || type == Integer.class) {
            return 1;
        }
        if (type == long.class || type == Long.class) {
            return 1L;
        }
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.TRUE;
        }
        if (type == double.class || type == Double.class) {
            return 1.0d;
        }
        if (type == float.class || type == Float.class) {
            return 1.0f;
        }
        if (type.isEnum()) {
            Object[] constants = type.getEnumConstants();
            return (constants != null && constants.length > 0) ? constants[0] : null;
        }
        // For other reference types we return null (cannot create a generic instance here)
        return null;
    }
}
