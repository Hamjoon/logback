package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the {@code resetForReuse()} method of {@link Model}.
 *
 * The method must:
 * <ul>
 *   <li>reset the {@code handled} flag to {@code false}</li>
 *   <li>reset the {@code skipped} flag to {@code false}</li>
 *   <li>recursively invoke {@code resetForReuse()} on all sub‑models</li>
 * </ul>
 */
public class Model_resetForReuse_6_SBDTest {

    /**
     * Verifies that {@code resetForReuse()} clears the flags on the model itself
     * and on each of its sub‑models.
     */
    @Test
    public void testResetForReuse() throws Exception {
        // -----------------------------------------------------------------
        // Create a concrete instance of Model (Model is abstract, so we use an
        // anonymous subclass). No abstract behaviour is required for this test.
        // -----------------------------------------------------------------
        Model parent = new Model() { };
        Model child  = new Model() { };

        // -----------------------------------------------------------------
        // Use reflection to set the private fields {@code handled},
        // {@code skipped} and {@code subModels} to known values.
        // -----------------------------------------------------------------
        setBoolean(parent, "handled", true);
        setBoolean(parent, "skipped", true);
        setBoolean(child,  "handled", true);
        setBoolean(child,  "skipped", true);

        // Populate the sub‑model list of the parent with the child.
        List<Model> subList = new ArrayList<>();
        subList.add(child);
        setObject(parent, "subModels", subList);

        // -----------------------------------------------------------------
        // Invoke the method under test.
        // -----------------------------------------------------------------
        parent.resetForReuse();

        // -----------------------------------------------------------------
        // Verify that the flags on the parent have been cleared.
        // -----------------------------------------------------------------
        assertFalse("parent.handled should be false after resetForReuse()", getBoolean(parent, "handled"));
        assertFalse("parent.skipped should be false after resetForReuse()", getBoolean(parent, "skipped"));

        // -----------------------------------------------------------------
        // Verify that the flags on the child have also been cleared,
        // proving the recursive behaviour.
        // -----------------------------------------------------------------
        assertFalse("child.handled should be false after resetForReuse()", getBoolean(child, "handled"));
        assertFalse("child.skipped should be false after resetForReuse()", getBoolean(child, "skipped"));
    }

    // -----------------------------------------------------------------
    // Helper methods that hide the reflection boiler‑plate.
    // -----------------------------------------------------------------
    private static void setBoolean(Object target, String fieldName, boolean value) throws Exception {
        Field f = getField(target.getClass(), fieldName);
        f.setBoolean(target, value);
    }

    private static boolean getBoolean(Object target, String fieldName) throws Exception {
        Field f = getField(target.getClass(), fieldName);
        return f.getBoolean(target);
    }

    private static void setObject(Object target, String fieldName, Object value) throws Exception {
        Field f = getField(target.getClass(), fieldName);
        f.set(target, value);
    }

    /**
     * Retrieves a {@link Field} from the given class or any of its super‑classes.
     *
     * @param clazz     the class to start the search from
     * @param fieldName the name of the field
     * @return the {@link Field} object, made accessible
     * @throws NoSuchFieldException if the field cannot be found in the class hierarchy
     */
    private static Field getField(Class<?> clazz, String fieldName) throws Exception {
        Class<?> current = clazz;
        while (current != null) {
            try {
                Field f = current.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                // Continue searching in the superclass
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(fieldName);
    }
}
