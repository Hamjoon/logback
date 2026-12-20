package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link DefineModel#mirror(Model)}.
 * The test creates two {@link DefineModel} instances, populates the source
 * with values via reflection (to avoid depending on the presence of public
 * setters), invokes the protected {@code mirror} method on the target and
 * then verifies that the target's internal state matches the source.
 */
public class DefineModel_mirror_2_STest {

    @Test
    public void testMirror() throws Exception {
        // Create source and target DefineModel instances (anonymous subclasses
        // in case DefineModel is abstract).
        DefineModel source = new DefineModel() {};
        DefineModel target = new DefineModel() {};

        // Populate source fields via reflection.
        setField(source, "name", "myTestName");
        setField(source, "value", "myTestValue");
        setField(source, "scope", "myTestScope");

        // Invoke the protected mirror method (accessible because we are in the same package).
        target.mirror(source);

        // Verify that the target now contains the same field values as the source.
        assertEquals("myTestName", getField(target, "name"));
        assertEquals("myTestValue", getField(target, "value"));
        assertEquals("myTestScope", getField(target, "scope"));
    }

    /**
     * Helper to set a private/protected field via reflection.
     */
    private static void setField(Object obj, String fieldName, Object value) throws Exception {
        Field f = findField(obj.getClass(), fieldName);
        f.setAccessible(true);
        f.set(obj, value);
    }

    /**
     * Helper to get a private/protected field value via reflection.
     */
    private static Object getField(Object obj, String fieldName) throws Exception {
        Field f = findField(obj.getClass(), fieldName);
        f.setAccessible(true);
        return f.get(obj);
    }

    /**
     * Walks the class hierarchy to locate the declared field.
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
        throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy of " + clazz);
    }
}
