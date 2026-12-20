package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@link ComponentModel#toString()} implementation.
 *
 * The original test failed with {@code NoSuchFieldException: tag} because the
 * fields {@code tag}, {@code className} and {@code bodyText} are declared in a
 * superclass of {@link ComponentModel}.  The fix looks up the fields in the
 * whole class hierarchy instead of only in {@link ComponentModel} itself.
 */
public class ComponentModel_toString_5_SBTest {

    @Test
    public void testToString() throws Exception {
        // Create an anonymous concrete instance of the (possibly abstract) ComponentModel
        ComponentModel model = new ComponentModel() {};

        // Prepare test data
        String expectedTag = "myTag";
        String expectedClassName = "com.example.MyClass";
        String expectedBodyText = "some body text";

        // Use reflection to set the (possibly inherited) fields that toString() reads.
        setField(model, "tag", expectedTag);
        setField(model, "className", expectedClassName);
        setField(model, "bodyText", expectedBodyText);

        // Build the expected string according to the implementation contract.
        String expected = model.getClass().getSimpleName()
                + " [tag=" + expectedTag
                + ", className=" + expectedClassName
                + ", bodyText=" + expectedBodyText
                + "]";

        // Verify that toString() returns the expected representation.
        assertEquals(expected, model.toString());
    }

    /**
     * Sets a field (even if it is declared in a superclass) on the given target
     * object.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the field
     * @param value     the value to assign
     * @throws Exception if the field cannot be found or accessed
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = findField(target.getClass(), fieldName);
        if (field == null) {
            throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy of " + target.getClass());
        }
        field.setAccessible(true);
        field.set(target, value);
    }

    /**
     * Walks up the class hierarchy to locate a field with the given name.
     *
     * @param clazz     the class to start the search from
     * @param fieldName the name of the field to locate
     * @return the {@link Field} object, or {@code null} if not found
     */
    private static Field findField(Class<?> clazz, String fieldName) {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                // Continue searching in the superclass
                current = current.getSuperclass();
            }
        }
        return null;
    }
}
