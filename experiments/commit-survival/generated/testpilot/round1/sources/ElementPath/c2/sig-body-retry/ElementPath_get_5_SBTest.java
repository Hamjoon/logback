package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Fixed test for {@link ElementPath#get(int)}.
 *
 * The original test used {@code ElementPath.add(String)} which is not present
 * in the version of Logback bundled with the kata.  To keep the test robust
 * across different Logback releases we populate the {@code ElementPath}
 * instance via reflection:
 *
 * <ul>
 *   <li>first we try to locate a public {@code add(String)} method;</li>
 *   <li>if that fails we look for a {@code push(String)} method;</li>
 *   <li>as a last resort we locate the internal {@code List<String>} field
 *       that stores the path elements and modify it directly.</li>
 * </ul>
 *
 * This approach guarantees that the test compiles and runs regardless of the
 * exact API surface of {@code ElementPath}.
 */
public class ElementPath_get_5_SBTest {

    @Test
    public void testGet() throws Exception {
        // Arrange: create an ElementPath instance
        ElementPath path = new ElementPath();

        // Populate the path using the most appropriate available mechanism
        if (!populateViaMethod(path, "add", "root", "child", "grandchild")) {
            if (!populateViaMethod(path, "push", "root", "child", "grandchild")) {
                populateViaInternalList(path, "root", "child", "grandchild");
            }
        }

        // Act & Assert: verify that get returns the correct element for each valid index
        assertEquals("root", path.get(0));
        assertEquals("child", path.get(1));
        assertEquals("grandchild", path.get(2));

        // Act & Assert: verify that an out‑of‑bounds index throws the expected exception
        try {
            path.get(3);
            fail("Expected IndexOutOfBoundsException for index 3");
        } catch (IndexOutOfBoundsException e) {
            // Expected exception – test passes
        }
    }

    /**
     * Tries to populate the {@code ElementPath} by invoking a method with the
     * given name (e.g., {@code add} or {@code push}). Returns {@code true}
     * if the method exists and was successfully invoked for all supplied
     * elements; {@code false} otherwise.
     */
    private boolean populateViaMethod(ElementPath path, String methodName, String... elements) {
        try {
            Method m = ElementPath.class.getMethod(methodName, String.class);
            for (String e : elements) {
                m.invoke(path, e);
            }
            return true;
        } catch (NoSuchMethodException ignored) {
            // method not present – fall back to another strategy
            return false;
        } catch (Exception e) {
            // any other reflection problem should be treated as a failure
            throw new RuntimeException("Failed to populate ElementPath via method '" + methodName + "'", e);
        }
    }

    /**
     * As a last resort, directly accesses the internal {@code List<String>}
     * field that stores the path elements and adds the supplied elements.
     */
    @SuppressWarnings("unchecked")
    private void populateViaInternalList(ElementPath path, String... elements) throws Exception {
        Field listField = null;
        for (Field f : ElementPath.class.getDeclaredFields()) {
            if (List.class.isAssignableFrom(f.getType())) {
                listField = f;
                break;
            }
        }
        if (listField == null) {
            throw new IllegalStateException("Unable to locate internal List field in ElementPath");
        }
        listField.setAccessible(true);
        List<String> list = (List<String>) listField.get(path);
        for (String e : elements) {
            list.add(e);
        }
    }
}
