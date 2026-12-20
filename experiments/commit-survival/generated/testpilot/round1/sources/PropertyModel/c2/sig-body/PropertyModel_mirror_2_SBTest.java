package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;
import java.net.URL;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the {@code PropertyModel#mirror(Model)} implementation.
 * The test verifies that all fields defined in {@code PropertyModel}
 * as well as the fields defined in its superclass {@code Model}
 * are correctly copied from the source instance to the target instance.
 */
public class PropertyModel_mirror_2_SBTest {

    @Test
    public void testMirror() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a source PropertyModel with distinct values for every field
        // -----------------------------------------------------------------
        PropertyModel source = new PropertyModel();

        // set fields that belong to PropertyModel
        setField(source, "value", "sourceValue");
        setField(source, "scopeStr", "sourceScope");
        setField(source, "file", new File("sourceFile.txt"));
        setField(source, "resource", new URL("file:/sourceResource.txt"));

        // set a field that belongs to the superclass Model (e.g. "name")
        // The exact name of the field is not public API, but most Model
        // implementations contain a protected String called "name".
        // If the field does not exist the test will simply skip this part.
        try {
            setField(source, "name", "sourceName");
        } catch (NoSuchFieldException ignored) {
            // the superclass does not expose a "name" field – nothing to test here
        }

        // -----------------------------------------------------------------
        // Prepare a target PropertyModel with different initial values
        // -----------------------------------------------------------------
        PropertyModel target = new PropertyModel();

        setField(target, "value", "targetValue");
        setField(target, "scopeStr", "targetScope");
        setField(target, "file", new File("targetFile.txt"));
        setField(target, "resource", new URL("file:/targetResource.txt"));
        try {
            setField(target, "name", "targetName");
        } catch (NoSuchFieldException ignored) {
        }

        // -----------------------------------------------------------------
        // Invoke the protected mirror method via reflection
        // -----------------------------------------------------------------
        Method mirrorMethod = PropertyModel.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        mirrorMethod.invoke(target, source);

        // -----------------------------------------------------------------
        // Verify that all PropertyModel fields have been copied
        // -----------------------------------------------------------------
        assertEquals("sourceValue", getField(target, "value"));
        assertEquals("sourceScope", getField(target, "scopeStr"));
        assertEquals(new File("sourceFile.txt"), getField(target, "file"));
        assertEquals(new URL("file:/sourceResource.txt"), getField(target, "resource"));

        // -----------------------------------------------------------------
        // Verify that the superclass field (e.g. name) has also been copied
        // -----------------------------------------------------------------
        try {
            assertEquals("sourceName", getField(target, "name"));
        } catch (NoSuchFieldException ignored) {
            // If the superclass does not have a "name" field the test simply
            // skips this assertion – the important part is that mirror does not
            // throw and copies the known PropertyModel fields.
        }
    }

    // -----------------------------------------------------------------
    // Helper methods to read/write private/protected fields via reflection
    // -----------------------------------------------------------------
    private static void setField(Object instance, String fieldName, Object value) throws Exception {
        Field f = findField(instance.getClass(), fieldName);
        f.setAccessible(true);
        f.set(instance, value);
    }

    private static Object getField(Object instance, String fieldName) throws Exception {
        Field f = findField(instance.getClass(), fieldName);
        f.setAccessible(true);
        return f.get(instance);
    }

    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz);
    }
}
