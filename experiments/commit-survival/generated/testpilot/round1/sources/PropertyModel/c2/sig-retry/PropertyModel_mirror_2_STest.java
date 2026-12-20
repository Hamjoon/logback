package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_mirror_2_STest {

    @Test
    public void testMirror() throws Exception {
        // arrange – source model with known state
        PropertyModel source = new PropertyModel();
        setField(source, "name", "myProp");
        setField(source, "value", "myValue");
        setField(source, "scope", "context");

        // arrange – target model with different initial state
        PropertyModel target = new PropertyModel();
        setField(target, "name", "other");
        setField(target, "value", "otherValue");
        setField(target, "scope", "system");

        // act – copy state from source into target
        target.mirror(source);

        // assert – all relevant fields have been mirrored
        assertEquals("myProp", getField(target, "name"));
        assertEquals("myValue", getField(target, "value"));
        assertEquals("context", getField(target, "scope"));
    }

    // -----------------------------------------------------------------------
    // Helper methods that use reflection to read/write private fields of
    // PropertyModel (or any of its super‑classes). This keeps the test
    // independent of the actual accessor names while still verifying the
    // internal state after mirroring.
    // -----------------------------------------------------------------------
    private static void setField(Object obj, String fieldName, Object value) throws Exception {
        java.lang.reflect.Field f = findField(obj.getClass(), fieldName);
        f.setAccessible(true);
        f.set(obj, value);
    }

    private static Object getField(Object obj, String fieldName) throws Exception {
        java.lang.reflect.Field f = findField(obj.getClass(), fieldName);
        f.setAccessible(true);
        return f.get(obj);
    }

    /**
     * Walks the class hierarchy to locate a declared field with the given name.
     *
     * @param clazz the class to start the search from
     * @param fieldName the name of the field to locate
     * @return the {@link java.lang.reflect.Field} object
     * @throws NoSuchFieldException if the field cannot be found in the hierarchy
     */
    private static java.lang.reflect.Field findField(Class<?> clazz, String fieldName) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                // try the superclass
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy of " + clazz.getName());
    }
}
