package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Tests for {@link ElementPath#pop()}.
 *
 * This version avoids direct calls to {@code getElementPath()} and
 * {@code getElementPathAsList()} because those methods are not present in the
 * version of {@code ElementPath} used for the kata.  Instead it uses the
 * {@code toString()} representation for the path and reflection to obtain the
 * internal list that stores the individual elements.
 */
public class ElementPath_pop_6_STest {

    /**
     * Helper that extracts the internal {@code List<String>} named {@code elementPath}
     * from an {@link ElementPath} instance via reflection.
     */
    @SuppressWarnings("unchecked")
    private static List<String> getInternalList(ElementPath elementPath) throws Exception {
        Field f = ElementPath.class.getDeclaredField("elementPath");
        f.setAccessible(true);
        return (List<String>) f.get(elementPath);
    }

    /**
     * Helper that builds a path string from a list of elements using '/' as a separator.
     */
    private static String buildPathString(List<String> elements) {
        return elements.stream().collect(Collectors.joining("/"));
    }

    @Test
    public void testPop() throws Exception {
        // Arrange: create a fresh ElementPath and push a known hierarchy.
        ElementPath elementPath = new ElementPath();
        elementPath.push("root");
        elementPath.push("child");
        elementPath.push("grandchild");

        // Verify the initial state.
        List<String> asList = getInternalList(elementPath);
        assertEquals(3, asList.size());
        assertEquals("root", asList.get(0));
        assertEquals("child", asList.get(1));
        assertEquals("grandchild", asList.get(2));
        assertEquals("root/child/grandchild", elementPath.toString());

        // Act: pop the last element.
        elementPath.pop();

        // Assert: the path should now be "root/child".
        asList = getInternalList(elementPath);
        assertEquals(2, asList.size());
        assertEquals("root", asList.get(0));
        assertEquals("child", asList.get(1));
        assertEquals("root/child", elementPath.toString());

        // Act: pop again to remove "child".
        elementPath.pop();

        // Assert: only "root" should remain.
        asList = getInternalList(elementPath);
        assertEquals(1, asList.size());
        assertEquals("root", asList.get(0));
        assertEquals("root", elementPath.toString());

        // Act: pop the final element.
        elementPath.pop();

        // Assert: the path should be empty (empty string) and the list empty.
        asList = getInternalList(elementPath);
        assertTrue(asList.isEmpty());
        assertEquals("", elementPath.toString());
    }
}
