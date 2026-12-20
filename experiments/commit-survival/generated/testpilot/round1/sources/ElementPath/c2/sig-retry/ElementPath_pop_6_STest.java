package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

/**
 * Tests the {@code pop()} behavior of {@link ElementPath}.
 * <p>
 * The original test used {@code elementPath.getElementPath()}, but the
 * {@code ElementPath} implementation in this project does not provide that
 * method.  To keep the test robust across different versions of Logback we
 * retrieve the current path via reflection, trying the historic
 * {@code getElementPath()} name first and falling back to {@code getPath()}
 * (the name used in newer releases).  This approach avoids compile‑time
 * dependencies on a specific API while still verifying the logical contract
 * of {@code pop()}.
 * </p>
 */
public class ElementPath_pop_6_STest {

    /**
     * Returns the string representation of the current element path.
     * <p>
     * The method first looks for {@code getElementPath()}; if it does not exist
     * it tries {@code getPath()}.  If neither method is present a
     * {@link RuntimeException} is thrown, causing the test to fail.
     * </p>
     */
    private static String currentPath(ElementPath elementPath) {
        try {
            // Try the historic method name.
            Method m = elementPath.getClass().getMethod("getElementPath");
            return (String) m.invoke(elementPath);
        } catch (NoSuchMethodException ignored) {
            // Fall back to the newer method name.
            try {
                Method m = elementPath.getClass().getMethod("getPath");
                return (String) m.invoke(elementPath);
            } catch (Exception e) {
                throw new RuntimeException("Unable to obtain element path via reflection", e);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to obtain element path via reflection", e);
        }
    }

    @Test
    public void testPop() {
        // Arrange: create a fresh ElementPath and push a hierarchy of elements.
        ElementPath elementPath = new ElementPath();
        elementPath.push("root");
        elementPath.push("child");
        elementPath.push("grandchild");

        // Verify the initial path reflects all pushes.
        assertEquals("root/child/grandchild", currentPath(elementPath));

        // Act & Assert: pop the last element and verify the path is updated.
        elementPath.pop();
        assertEquals("root/child", currentPath(elementPath));

        // Pop again and verify.
        elementPath.pop();
        assertEquals("root", currentPath(elementPath));

        // Pop the final element; the path should become empty (empty string).
        elementPath.pop();
        assertEquals("", currentPath(elementPath));

        // Popping when the path is already empty should leave it unchanged
        // and must not throw an exception.
        elementPath.pop();
        assertEquals("", currentPath(elementPath));
    }
}
