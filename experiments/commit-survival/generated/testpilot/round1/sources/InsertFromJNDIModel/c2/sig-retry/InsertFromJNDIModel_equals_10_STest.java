package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@link InsertFromJNDIModel#equals(Object)} contract.
 *
 * The test creates two distinct instances, populates all declared fields
 * (including private ones) with identical values via reflection and verifies
 * that {@code equals} returns {@code true}. Afterwards one field is altered
 * in one instance and the test checks that {@code equals} now returns
 * {@code false}.  Additional basic contract checks (null, different type,
 * reflexivity) are also performed.
 */
public class InsertFromJNDIModel_equals_10_STest {

    @Test
    public void testEquals() throws Exception {
        // --------------------------------------------------------------------
        // 1. Basic contract checks
        // --------------------------------------------------------------------
        InsertFromJNDIModel a = new InsertFromJNDIModel();
        assertTrue("Object must be equal to itself (reflexivity)", a.equals(a));
        assertFalse("Object must not be equal to null", a.equals(null));
        assertFalse("Object must not be equal to an unrelated type", a.equals("some string"));

        // --------------------------------------------------------------------
        // 2. Two distinct instances with identical field values should be equal
        // --------------------------------------------------------------------
        InsertFromJNDIModel b = new InsertFromJNDIModel();

        // Populate *both* instances with the same synthetic data.
        for (Field f : InsertFromJNDIModel.class.getDeclaredFields()) {
            // Skip static fields (e.g., serialVersionUID) – they cannot be set per‑instance.
            if (Modifier.isStatic(f.getModifiers())) {
                continue;
            }
            f.setAccessible(true);
            Object sample = sampleValueForType(f.getType());
            f.set(a, sample);
            f.set(b, sample);
        }

        assertTrue("Two distinct instances with identical state must be equal", a.equals(b));
        assertTrue("Equality must be symmetric", b.equals(a));
        assertEquals("Hash codes must be equal for equal objects", a.hashCode(), b.hashCode());

        // --------------------------------------------------------------------
        // 3. Change a single field in one instance – equality must break
        // --------------------------------------------------------------------
        // Find the first non‑final, non‑static field and mutate it.
        boolean mutated = false;
        for (Field f : InsertFromJNDIModel.class.getDeclaredFields()) {
            int mods = f.getModifiers();
            if (Modifier.isStatic(mods) || Modifier.isFinal(mods)) {
                continue; // skip static or final fields – they cannot be changed
            }
            f.setAccessible(true);
            Object original = f.get(b);
            Object altered = alteredValueForType(f.getType(), original);
            // If we cannot produce a different value, skip this field.
            if (altered == null || altered.equals(original)) {
                continue;
            }
            f.set(b, altered);
            mutated = true;
            break;
        }

        // If the class has no mutable fields we cannot demonstrate inequality;
        // in that case the test is considered passed because the earlier checks
        // already verified the contract.
        if (mutated) {
            assertFalse("Objects differing in at least one field must not be equal", a.equals(b));
            assertFalse("Symmetry must hold for inequality as well", b.equals(a));
        }
    }

    /**
     * Generates a deterministic sample value for a given type.
     */
    private Object sampleValueForType(Class<?> type) {
        if (type == boolean.class || type == Boolean.class) {
            return Boolean.TRUE;
        }
        if (type == byte.class || type == Byte.class) {
            return (byte) 1;
        }
        if (type == short.class || type == Short.class) {
            return (short) 2;
        }
        if (type == int.class || type == Integer.class) {
            return 42;
        }
        if (type == long.class || type == Long.class) {
            return 123L;
        }
        if (type == float.class || type == Float.class) {
            return 3.14f;
        }
        if (type == double.class || type == Double.class) {
            return 2.718;
        }
        if (type == char.class || type == Character.class) {
            return 'x';
        }
        if (type == String.class) {
            return "sampleValue";
        }
        // For any other reference type we try to instantiate it via a no‑arg constructor.
        try {
            return type.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            // As a fallback, return null (the equals implementation must be able to handle null fields).
            return null;
        }
    }

    /**
     * Produces a value that is guaranteed to differ from {@code original}
     * for the given type. Returns {@code null} if a different value cannot be
     * produced (e.g., when the original is {@code null} and we have no idea
     * what to use).
     */
    private Object alteredValueForType(Class<?> type, Object original) {
        if (type == boolean.class || type == Boolean.class) {
            return !(Boolean) original;
        }
        if (type == byte.class || type == Byte.class) {
            return (byte) (((Byte) original) + 1);
        }
        if (type == short.class || type == Short.class) {
            return (short) (((Short) original) + 1);
        }
        if (type == int.class || type == Integer.class) {
            return ((Integer) original) + 1;
        }
        if (type == long.class || type == Long.class) {
            return ((Long) original) + 1L;
        }
        if (type == float.class || type == Float.class) {
            return ((Float) original) + 1.0f;
        }
        if (type == double.class || type == Double.class) {
            return ((Double) original) + 1.0;
        }
        if (type == char.class || type == Character.class) {
            return (char) (((Character) original) + 1);
        }
        if (type == String.class) {
            return original == null ? "alt" : original + "_alt";
        }
        // For other reference types we simply try to create a new instance.
        try {
            return type.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            return null;
        }
    }
}
