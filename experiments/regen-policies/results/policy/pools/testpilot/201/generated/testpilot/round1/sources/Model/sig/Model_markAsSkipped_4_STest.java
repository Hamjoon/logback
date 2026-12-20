// Use this package and copy the imports your test needs.
package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test class for {@link Model#markAsSkipped()}.
 * <p>
 * The test verifies that invoking {@code markAsSkipped()} changes the internal
 * {@code skipped} flag of a {@link Model} instance from {@code false} to {@code true}.
 * The flag is accessed via reflection because the {@code Model} API does not expose
 * a public accessor for it.
 * </p>
 */
public class Model_markAsSkipped_4_STest {

    @Test
    public void testMarkAsSkipped() throws Exception {
        // Arrange: create a fresh Model instance
        Model model = new Model();

        // Pre‑condition: the internal 'skipped' flag should be false (or not set)
        Boolean before = (Boolean) getFieldValue(model, "skipped");
        // If the field does not exist or is null, treat it as false for the purpose of the test
        assertTrue("Pre‑condition failed: 'skipped' flag should be false or null before marking.",
                before == null || Boolean.FALSE.equals(before));

        // Act: mark the model as skipped
        model.markAsSkipped();

        // Assert: the internal 'skipped' flag must now be true
        Boolean after = (Boolean) getFieldValue(model, "skipped");
        assertNotNull("The 'skipped' flag should be non‑null after calling markAsSkipped().", after);
        assertTrue("The 'skipped' flag should be true after calling markAsSkipped().", after);
    }

    /**
     * Utility method that uses reflection to read a (possibly private) field value.
     *
     * @param target    the object from which to read the field
     * @param fieldName the name of the field
     * @return the field's value
     * @throws NoSuchFieldException   if the field does not exist
     * @throws IllegalAccessException if the field cannot be accessed
     */
    private static Object getFieldValue(Object target, String fieldName)
            throws NoSuchFieldException, IllegalAccessException {
        Class<?> clazz = target.getClass();
        Field field = null;
        // Walk the class hierarchy to find the field (in case it's declared in a superclass)
        while (clazz != null) {
            try {
                field = clazz.getDeclaredField(fieldName);
                break;
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        if (field == null) {
            throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy.");
        }
        field.setAccessible(true);
        return field.get(target);
    }
}
