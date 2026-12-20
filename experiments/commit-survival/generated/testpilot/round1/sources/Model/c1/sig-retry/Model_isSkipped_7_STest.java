package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Model#isSkipped()}.
 *
 * The {@code Model} class contains a private {@code boolean skip} field that
 * determines the result of {@code isSkipped()}.  The default value of this
 * field is {@code false}.  This test verifies the default behaviour and also
 * confirms that changing the field via reflection influences the method
 * outcome.
 */
public class Model_isSkipped_7_STest {

    @Test
    public void testIsSkipped() throws Exception {
        // Create a concrete instance of Model (it is abstract in the library)
        Model model = new Model() {};

        // By default the model should not be skipped.
        assertFalse("Model should not be skipped by default", model.isSkipped());

        // Use reflection to flip the private 'skip' flag to true.
        // The field may be declared in a superclass, so we search the hierarchy.
        Field skipField = findFieldRecursively(Model.class, "skip");
        skipField.setAccessible(true);
        skipField.setBoolean(model, true);

        // Now isSkipped() must reflect the changed state.
        assertTrue("Model should be reported as skipped after flag change", model.isSkipped());
    }

    /**
     * Walks up the class hierarchy to locate a field with the given name.
     *
     * @param clazz the class to start the search from
     * @param name  the field name
     * @return the {@link Field} object
     * @throws NoSuchFieldException if the field cannot be found in the hierarchy
     */
    private static Field findFieldRecursively(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }
}
