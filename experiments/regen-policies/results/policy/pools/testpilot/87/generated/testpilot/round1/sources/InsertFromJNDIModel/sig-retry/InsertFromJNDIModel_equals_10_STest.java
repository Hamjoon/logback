package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests for {@link InsertFromJNDIModel#equals(Object)}.
 * The test covers the contract of {@code equals}:
 * <ul>
 *   <li>reflexive</li>
 *   <li>symmetric</li>
 *   <li>null comparison</li>
 *   <li>different type comparison</li>
 *   <li>field‑by‑field equality</li>
 *   <li>inequality when a field differs</li>
 * </ul>
 */
public class InsertFromJNDIModel_equals_10_STest {

    @Test
    public void testEquals() throws Exception {
        // two fresh instances
        InsertFromJNDIModel a = new InsertFromJNDIModel();
        InsertFromJNDIModel b = new InsertFromJNDIModel();

        // Populate every declared, non‑static, non‑final field with a deterministic value
        for (Field f : InsertFromJNDIModel.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) || Modifier.isFinal(f.getModifiers())) {
                continue; // skip serialVersionUID and any other constants
            }
            f.setAccessible(true);
            Class<?> type = f.getType();
            Object value;
            if (type == String.class) {
                value = "sameValue";
            } else if (type == int.class || type == Integer.class) {
                value = 123;
            } else if (type == long.class || type == Long.class) {
                value = 123L;
            } else if (type == boolean.class || type == Boolean.class) {
                value = Boolean.TRUE;
            } else if (type.isEnum()) {
                value = type.getEnumConstants()[0];
            } else {
                // For any other reference type we simply leave it null;
                // such fields are not part of the equality contract in the
                // current Logback model implementation.
                continue;
            }
            f.set(a, value);
            f.set(b, value);
        }

        // ---- basic contract checks -------------------------------------------------
        assertTrue("reflexive", a.equals(a));
        assertTrue("symmetric (a,b)", a.equals(b));
        assertTrue("symmetric (b,a)", b.equals(a));
        assertFalse("null comparison", a.equals(null));
        assertFalse("different type comparison", a.equals("someString"));

        // ---- modify a single field and verify inequality ---------------------------
        Field[] fields = InsertFromJNDIModel.class.getDeclaredFields();
        for (Field f : fields) {
            if (Modifier.isStatic(f.getModifiers()) || Modifier.isFinal(f.getModifiers())) {
                continue; // cannot modify static/final fields
            }
            f.setAccessible(true);
            Class<?> type = f.getType();

            if (type == String.class) {
                f.set(b, "differentValue");
            } else if (type == int.class || type == Integer.class) {
                f.set(b, 999);
            } else if (type == long.class || type == Long.class) {
                f.set(b, 999L);
            } else if (type == boolean.class || type == Boolean.class) {
                f.set(b, Boolean.FALSE);
            } else if (type.isEnum()) {
                Object[] constants = type.getEnumConstants();
                if (constants.length > 1) {
                    f.set(b, constants[1]); // pick a different enum constant
                } else {
                    // only one constant – cannot change, continue to next field
                    continue;
                }
            } else {
                // unsupported type for mutation – continue
                continue;
            }
            // we have successfully mutated one field, break out of the loop
            break;
        }

        assertFalse("objects should differ after a field change", a.equals(b));
    }
}
