package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code mirror(Model)} method of {@link TimestampModel}.
 * The test creates a source {@code TimestampModel}, populates its state via
 * reflection, then mirrors that state into a target instance using a
 * subclass that exposes the protected method. Finally it verifies that the
 * three fields specific to {@code TimestampModel} have been copied correctly.
 */
public class TimestampModel_mirror_2_SBTest {

    /**
     * Helper subclass that makes the protected {@code mirror(Model)} method
     * publicly accessible for testing.
     */
    private static class ExposedTimestampModel extends TimestampModel {
        public void exposeMirror(Model that) {
            // Calls the protected method in the superclass.
            super.mirror(that);
        }
    }

    @Test
    public void testMirror() throws Exception {
        // --- arrange ---------------------------------------------------------
        // source model with known state
        TimestampModel source = new TimestampModel();

        // set the fields that mirror() should copy
        setField(source, "datePattern", "yyyy-MM-dd");
        setField(source, "timeReference", "Context");
        setField(source, "scopeStr", "someScope");

        // target model that will receive the state
        ExposedTimestampModel target = new ExposedTimestampModel();

        // --- act -------------------------------------------------------------
        target.exposeMirror(source);

        // --- assert ----------------------------------------------------------
        assertEquals("yyyy-MM-dd", getField(target, "datePattern"));
        assertEquals("Context", getField(target, "timeReference"));
        assertEquals("someScope", getField(target, "scopeStr"));
    }

    /**
     * Utility method to set a (possibly private) field via reflection.
     */
    private static void setField(Object obj, String fieldName, Object value) throws Exception {
        Field f = findField(obj.getClass(), fieldName);
        f.setAccessible(true);
        f.set(obj, value);
    }

    /**
     * Utility method to read a (possibly private) field via reflection.
     */
    @SuppressWarnings("unchecked")
    private static <T> T getField(Object obj, String fieldName) throws Exception {
        Field f = findField(obj.getClass(), fieldName);
        f.setAccessible(true);
        return (T) f.get(obj);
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
        throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy of " + clazz);
    }
}
