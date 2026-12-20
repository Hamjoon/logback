package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Fixed test for {@link TimestampModel#mirror(TimestampModel)}.
 *
 * The original test failed with {@code NoSuchFieldException: pattern} because the
 * fields {@code pattern} and {@code timeZone} are declared in a superclass of
 * {@code TimestampModel}.  The helper methods below now walk the class hierarchy
 * to locate the fields, allowing the test to set and read the internal state
 * regardless of where the fields are actually declared.
 */
public class TimestampModel_mirror_2_STest {

    @Test
    public void testMirror() throws Exception {
        // create source model and set its internal state via reflection
        TimestampModel source = new TimestampModel();
        setField(source, "pattern", "yyyy-MM-dd");
        setField(source, "timeZone", "UTC");

        // create target model (empty) and invoke the protected mirror method
        TimestampModel target = new TimestampModel();
        // mirror is protected but we are in the same package, so we can call it directly
        target.mirror(source);

        // verify that the target now contains the same values as the source
        String targetPattern = (String) getField(target, "pattern");
        String targetTimeZone = (String) getField(target, "timeZone");

        assertEquals("yyyy-MM-dd", targetPattern);
        assertEquals("UTC", targetTimeZone);
    }

    /**
     * Sets a private/protected field (anywhere in the class hierarchy) via reflection.
     */
    private static void setField(Object obj, String fieldName, Object value) throws Exception {
        Field f = findField(obj.getClass(), fieldName);
        if (f == null) {
            throw new NoSuchFieldException(
                "Field '" + fieldName + "' not found in class hierarchy of " + obj.getClass());
        }
        f.setAccessible(true);
        f.set(obj, value);
    }

    /**
     * Retrieves a private/protected field (anywhere in the class hierarchy) via reflection.
     */
    private static Object getField(Object obj, String fieldName) throws Exception {
        Field f = findField(obj.getClass(), fieldName);
        if (f == null) {
            throw new NoSuchFieldException(
                "Field '" + fieldName + "' not found in class hierarchy of " + obj.getClass());
        }
        f.setAccessible(true);
        return f.get(obj);
    }

    /**
     * Walks up the class hierarchy to locate a declared field with the given name.
     *
     * @param clazz the class to start the search from
     * @param name  the field name
     * @return the {@link Field} if found, otherwise {@code null}
     */
    private static Field findField(Class<?> clazz, String name) {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                // try superclass
                current = current.getSuperclass();
            }
        }
        return null;
    }
}
