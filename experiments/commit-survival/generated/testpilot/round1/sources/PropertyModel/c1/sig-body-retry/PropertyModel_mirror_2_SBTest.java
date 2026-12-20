package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.lang.reflect.Field;

/**
 * Tests the {@link PropertyModel#mirror(Model)} implementation.
 * The test verifies that all fields defined in {@code PropertyModel}
 * as well as the fields inherited from {@code Model} are correctly
 * copied from the source instance to the target instance.
 */
public class PropertyModel_mirror_2_SBTest {

    @Test
    public void testMirror() throws Exception {
        // --- arrange ---------------------------------------------------------
        PropertyModel source = new PropertyModel();

        // set fields declared in PropertyModel
        setField(source, "value", "myValue");
        setField(source, "scopeStr", "context");
        // The 'file' field in PropertyModel is a String representing a file path,
        // not a java.io.File instance.
        setField(source, "file", "test.txt");
        setField(source, "resource", "classpath:myresource");

        // set a field declared in the superclass Model (e.g., "name")
        // The exact name of a Model field is not public API, but most
        // Logback Model implementations have a protected "name" field.
        // Using reflection makes the test robust even if the field is not
        // directly accessible.
        setField(source, "name", "propName");

        PropertyModel target = new PropertyModel();

        // --- act -------------------------------------------------------------
        target.mirror(source);

        // --- assert ----------------------------------------------------------
        assertEquals("myValue", getField(target, "value"));
        assertEquals("context", getField(target, "scopeStr"));
        assertEquals("test.txt", getField(target, "file"));
        assertEquals("classpath:myresource", getField(target, "resource"));
        assertEquals("propName", getField(target, "name"));
    }

    // -----------------------------------------------------------------------
    // Reflection helpers
    // -----------------------------------------------------------------------
    private static void setField(Object obj, String fieldName, Object value) throws Exception {
        Field field = findField(obj.getClass(), fieldName);
        field.setAccessible(true);
        field.set(obj, value);
    }

    private static Object getField(Object obj, String fieldName) throws Exception {
        Field field = findField(obj.getClass(), fieldName);
        field.setAccessible(true);
        return field.get(obj);
    }

    /**
     * Walks the class hierarchy to locate a declared field.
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
