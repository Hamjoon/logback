package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code mirror(Model)} method of {@link DefineModel}.
 * The test creates a source {@code DefineModel}, populates its internal state
 * via reflection, invokes {@code mirror} on a target instance and then
 * verifies that the target's state matches the source.
 */
public class DefineModel_mirror_2_STest {

    /**
     * Subclass that exposes the protected {@code mirror} method for testing.
     */
    private static class TestableDefineModel extends DefineModel {
        void invokeMirror(Model that) {
            // call the protected method from the subclass
            super.mirror(that);
        }
    }

    @Test
    public void testMirror() throws Exception {
        // --- arrange ---------------------------------------------------------
        // source model with known state
        DefineModel source = new DefineModel();

        // Populate the source's private fields via reflection.
        // The actual field names used by DefineModel are "name", "value" and "scope".
        // If the implementation changes, adjust the field names accordingly.
        setPrivateField(source, "name", "myName");
        setPrivateField(source, "value", "myValue");
        setPrivateField(source, "scope", "context");

        // target model that will receive the mirrored state
        TestableDefineModel target = new TestableDefineModel();

        // --- act -------------------------------------------------------------
        target.invokeMirror(source);

        // --- assert ----------------------------------------------------------
        // Verify that each field has been copied correctly.
        assertEquals("myName", getPrivateField(target, "name"));
        assertEquals("myValue", getPrivateField(target, "value"));
        assertEquals("context", getPrivateField(target, "scope"));
    }

    /**
     * Helper that sets a private field on the given object.
     */
    private static void setPrivateField(Object obj, String fieldName, Object value) throws Exception {
        Field f = findField(obj.getClass(), fieldName);
        f.setAccessible(true);
        f.set(obj, value);
    }

    /**
     * Helper that retrieves a private field value from the given object.
     */
    private static Object getPrivateField(Object obj, String fieldName) throws Exception {
        Field f = findField(obj.getClass(), fieldName);
        f.setAccessible(true);
        return f.get(obj);
    }

    /**
     * Walks the class hierarchy to locate the requested field.
     */
    private static Field findField(Class<?> clazz, String fieldName) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy of " + clazz.getName());
    }
}
