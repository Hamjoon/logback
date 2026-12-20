package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ImportModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code mirror(Model)} method of {@link ImportModel}.
 * The test creates a source {@code ImportModel}, populates its internal state
 * via reflection (to avoid reliance on package‑private setters), invokes the
 * protected {@code mirror} method on a target instance and then verifies that
 * the target's state matches the source.
 */
public class ImportModel_mirror_2_STest {

    /**
     * Helper subclass that makes the protected {@code mirror} method
     * publicly accessible for testing.
     */
    private static class TestableImportModel extends ImportModel {
        public void invokeMirror(Model that) {
            // The method we are testing is protected in the superclass.
            super.mirror(that);
        }
    }

    @Test
    public void testMirror() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Create the source model and set its internal "resource" field.
        ImportModel source = new ImportModel();
        setPrivateField(source, "resource", "classpath:sample.xml");

        // Create the target model that will receive the mirrored state.
        TestableImportModel target = new TestableImportModel();

        // ----- act -----------------------------------------------------------
        // Mirror the source into the target.
        target.invokeMirror(source);

        // ----- assert --------------------------------------------------------
        // Verify that the target now holds the same "resource" value as the source.
        String mirroredResource = (String) getPrivateField(target, "resource");
        assertEquals("classpath:sample.xml", mirroredResource);
    }

    /**
     * Utility method to set a private (or protected) field via reflection.
     *
     * @param obj   the object whose field should be modified
     * @param name  the name of the field
     * @param value the value to assign
     * @throws Exception if reflection fails
     */
    private static void setPrivateField(Object obj, String name, Object value) throws Exception {
        Field field = findField(obj.getClass(), name);
        field.setAccessible(true);
        field.set(obj, value);
    }

    /**
     * Utility method to read a private (or protected) field via reflection.
     *
     * @param obj  the object whose field should be read
     * @param name the name of the field
     * @return the field's current value
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object obj, String name) throws Exception {
        Field field = findField(obj.getClass(), name);
        field.setAccessible(true);
        return field.get(obj);
    }

    /**
     * Walks the class hierarchy to locate a declared field.
     *
     * @param clazz the class to start the search from
     * @param name  the field name
     * @return the {@link Field} object
     * @throws NoSuchFieldException if the field cannot be found
     */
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
