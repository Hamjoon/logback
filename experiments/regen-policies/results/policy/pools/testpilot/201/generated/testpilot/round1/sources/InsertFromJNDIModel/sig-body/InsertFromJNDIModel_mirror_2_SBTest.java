package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code mirror(Model)} method of {@link InsertFromJNDIModel}.
 * The test creates a source instance, populates its state, invokes {@code mirror}
 * on a target instance via reflection and then verifies that the relevant
 * fields have been copied.
 */
public class InsertFromJNDIModel_mirror_2_SBTest {

    @Test
    public void testMirror() throws Exception {
        // ----- arrange -------------------------------------------------------
        // source model – populated with distinct values
        InsertFromJNDIModel source = new InsertFromJNDIModel();
        setField(source, "as", "myAlias");
        setField(source, "envEntryName", "java:comp/env/jdbc/MyDS");
        setField(source, "scopeStr", "global");

        // target model – initially empty (all fields null)
        InsertFromJNDIModel target = new InsertFromJNDIModel();
        assertNull(getField(target, "as"));
        assertNull(getField(target, "envEntryName"));
        assertNull(getField(target, "scopeStr"));

        // ----- act -----------------------------------------------------------
        // invoke the protected mirror method via reflection
        Method mirrorMethod = InsertFromJNDIModel.class
                .getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        mirrorMethod.invoke(target, source);

        // ----- assert ---------------------------------------------------------
        // the three fields defined in InsertFromJNDIModel must have been copied
        assertEquals("myAlias", getField(target, "as"));
        assertEquals("java:comp/env/jdbc/MyDS", getField(target, "envEntryName"));
        assertEquals("global", getField(target, "scopeStr"));
    }

    /**
     * Utility to set a (possibly private/protected) field via reflection.
     */
    private static void setField(Object instance, String fieldName, Object value) throws Exception {
        Field f = findField(instance.getClass(), fieldName);
        f.setAccessible(true);
        f.set(instance, value);
    }

    /**
     * Utility to get a (possibly private/protected) field value via reflection.
     */
    @SuppressWarnings("unchecked")
    private static <T> T getField(Object instance, String fieldName) throws Exception {
        Field f = findField(instance.getClass(), fieldName);
        f.setAccessible(true);
        return (T) f.get(instance);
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
