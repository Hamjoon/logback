package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test for {@link ComponentModel#mirror(Model)}.
 *
 * The original test used non‑existent setters/getters (setName, setClazz, getName, getClazz).
 * The current {@code ComponentModel} implementation stores its state in private fields
 * without public accessor methods.  To keep the test independent of the exact API we
 * manipulate those fields via reflection.
 */
public class ComponentModel_mirror_2_STest {

    @Test
    public void testMirror() throws Exception {
        // --- create source model and initialise its state via reflection ---
        ComponentModel source = new ComponentModel();
        setField(source, "name", "myComponent");
        setField(source, "clazz", "com.example.MyClass");

        // --- create target model with a different initial state ---
        ComponentModel target = new ComponentModel();
        setField(target, "name", "otherComponent");
        setField(target, "clazz", "com.example.OtherClass");

        // invoke the protected mirror method (accessible because the test is in the same package)
        target.mirror(source);

        // --- verify that the target now mirrors the source ---
        assertEquals("myComponent", getField(target, "name"));
        assertEquals("com.example.MyClass", getField(target, "clazz"));
    }

    /** Helper to set a private field via reflection. */
    private static void setField(Object obj, String fieldName, Object value) throws Exception {
        Field f = findField(obj.getClass(), fieldName);
        f.setAccessible(true);
        f.set(obj, value);
    }

    /** Helper to get a private field value via reflection. */
    private static String getField(Object obj, String fieldName) throws Exception {
        Field f = findField(obj.getClass(), fieldName);
        f.setAccessible(true);
        return (String) f.get(obj);
    }

    /** Walks the class hierarchy to locate the requested field. */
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
