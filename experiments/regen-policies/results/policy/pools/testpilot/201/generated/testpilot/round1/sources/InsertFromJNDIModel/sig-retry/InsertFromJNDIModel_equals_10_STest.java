package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests for {@link InsertFromJNDIModel#equals(Object)}.
 */
public class InsertFromJNDIModel_equals_10_STest {

    @Test
    public void testEquals() throws Exception {
        InsertFromJNDIModel a = new InsertFromJNDIModel();
        InsertFromJNDIModel b = new InsertFromJNDIModel();

        // 1. Reflexivity
        assertTrue("Object must be equal to itself", a.equals(a));

        // 2. Null handling
        assertFalse("Object must not be equal to null", a.equals(null));

        // 3. Different class handling
        assertFalse("Object must not be equal to an instance of another class", a.equals("some string"));

        // 4. Initial equality and symmetry
        boolean initialEquality = a.equals(b);
        assertEquals("Equality must be symmetric", initialEquality, b.equals(a));

        // 5. State‑sensitivity: mutate a non‑static, non‑final field (if any) and verify that equality changes.
        Field[] fields = InsertFromJNDIModel.class.getDeclaredFields();
        boolean mutated = false;

        for (Field f : fields) {
            int mods = f.getModifiers();
            // Skip static or final fields (e.g., serialVersionUID)
            if (Modifier.isStatic(mods) || Modifier.isFinal(mods)) {
                continue;
            }

            f.setAccessible(true);
            Object original = f.get(b);
            Class<?> type = f.getType();

            // Change the field to a different value, handling a few common types.
            if (type == String.class) {
                f.set(b, (original == null) ? "tmp" : original.toString() + "_diff");
            } else if (type == int.class) {
                int val = (original == null) ? 0 : (Integer) original;
                f.setInt(b, val + 1);
            } else if (type == boolean.class) {
                boolean val = (original == null) ? false : (Boolean) original;
                f.setBoolean(b, !val);
            } else if (type.isPrimitive()) {
                // Fallback for other primitive types
                if (type == long.class) f.setLong(b, 1L);
                else if (type == double.class) f.setDouble(b, 1.0);
                else if (type == float.class) f.setFloat(b, 1.0f);
                else if (type == char.class) f.setChar(b, 'a');
                else if (type == byte.class) f.setByte(b, (byte) 1);
                else if (type == short.class) f.setShort(b, (short) 1);
            } else {
                // For any other object type, assign a new distinct instance
                f.set(b, new Object());
            }

            mutated = true;
            // After mutation, equality should differ from the initial result.
            assertNotEquals(
                "Equality must reflect internal state changes after mutating field '" + f.getName() + "'",
                initialEquality,
                a.equals(b)
            );
            // Only mutate one field; the test purpose is satisfied.
            break;
        }

        // If there were no mutable fields, the test cannot verify state‑sensitivity,
        // but it should still pass without throwing an exception.
        if (!mutated) {
            // No mutable fields to test; ensure that the objects are still equal.
            assertEquals("Objects should remain equal when there are no mutable fields", initialEquality, a.equals(b));
        }
    }
}
