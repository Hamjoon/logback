package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests the protected {@code mirror(Model)} method of {@link DefineModel}.
 * The test creates two concrete subclasses of {@code DefineModel},
 * populates the source instance's fields via reflection, invokes {@code mirror}
 * on the target instance and then verifies that all non‑static fields have
 * been copied correctly.
 */
public class DefineModel_mirror_2_STest {

    /**
     * Concrete subclass exposing the protected {@code mirror} method.
     */
    public static class TestDefineModel extends DefineModel {
        public void callMirror(Model that) {
            // invoke the protected method from the subclass
            super.mirror(that);
        }
    }

    @Test
    public void testMirror() throws Exception {
        // create source and target instances
        TestDefineModel source = new TestDefineModel();
        TestDefineModel target = new TestDefineModel();

        // Populate every non‑static field of the source with a deterministic value
        for (Field field : DefineModel.class.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) {
                continue; // ignore static fields
            }
            field.setAccessible(true);
            Class<?> type = field.getType();
            if (type == String.class) {
                field.set(source, "value_" + field.getName());
            } else if (type == int.class || type == Integer.class) {
                field.set(source, 123);
            } else if (type == boolean.class || type == Boolean.class) {
                field.set(source, true);
            } else if (type == long.class || type == Long.class) {
                field.set(source, 456L);
            } else if (type == double.class || type == Double.class) {
                field.set(source, 3.14);
            } else if (type == float.class || type == Float.class) {
                field.set(source, 2.71f);
            } else {
                // For any other reference type, set a generic non‑null placeholder
                field.set(source, new Object());
            }
        }

        // Invoke the protected mirror method via the subclass helper
        target.callMirror(source);

        // Verify that each non‑static field has been copied from source to target
        for (Field field : DefineModel.class.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers())) {
                continue; // ignore static fields
            }
            field.setAccessible(true);
            Object expected = field.get(source);
            Object actual = field.get(target);
            assertEquals("Field '" + field.getName() + "' should be mirrored", expected, actual);
        }
    }
}
