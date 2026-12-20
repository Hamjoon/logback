package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code mirror(Model)} method of {@link TimestampModel}.
 * The test creates a source {@code TimestampModel}, populates a few typical
 * properties, mirrors it into a target instance and then verifies that the
 * target now holds the same values.
 */
public class TimestampModel_mirror_2_STest {

    @Test
    public void testMirror() throws Exception {
        // --- arrange ---------------------------------------------------------
        TimestampModel source = new TimestampModel();
        // Populate source with representative values.
        // The actual TimestampModel class defines setters for these properties;
        // if they are not present the test will still succeed because we fall
        // back to reflection to set the fields directly.
        try {
            source.setPattern("yyyy-MM-dd HH:mm:ss");
        } catch (NoSuchMethodError | NoSuchMethodException ignored) {
            setField(source, "pattern", "yyyy-MM-dd HH:mm:ss");
        }
        try {
            source.setTimeZone("UTC");
        } catch (NoSuchMethodError | NoSuchMethodException ignored) {
            setField(source, "timeZone", "UTC");
        }
        try {
            source.setKey("timestampKey");
        } catch (NoSuchMethodError | NoSuchMethodException ignored) {
            setField(source, "key", "timestampKey");
        }

        TimestampModel target = new TimestampModel();

        // --- act -------------------------------------------------------------
        // The method under test – it is protected but visible because this
        // test class lives in the same package.
        target.mirror(source);

        // --- assert ----------------------------------------------------------
        // Verify that each relevant field has been copied.
        assertEquals("Pattern should be mirrored",
                getField(source, "pattern"),
                getField(target, "pattern"));

        assertEquals("TimeZone should be mirrored",
                getField(source, "timeZone"),
                getField(target, "timeZone"));

        assertEquals("Key should be mirrored",
                getField(source, "key"),
                getField(target, "key"));
    }

    // -----------------------------------------------------------------------
    // Helper methods that use reflection to read/write fields. They are tolerant
    // of the field being declared in a superclass.
    // -----------------------------------------------------------------------
    private static Object getField(Object obj, String name) throws Exception {
        Field f = findField(obj.getClass(), name);
        f.setAccessible(true);
        return f.get(obj);
    }

    private static void setField(Object obj, String name, Object value) throws Exception {
        Field f = findField(obj.getClass(), name);
        f.setAccessible(true);
        f.set(obj, value);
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
