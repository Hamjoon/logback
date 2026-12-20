package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests for {@link ElementPath#pop()}.
 */
public class ElementPath_pop_6_STest {

    @Test
    public void testPop() {
        // Arrange: create a fresh ElementPath and push a known hierarchy.
        ElementPath elementPath = new ElementPath();
        elementPath.push("root");
        elementPath.push("child");
        elementPath.push("grandchild");

        // Verify the initial state.
        assertEquals("root/child/grandchild", elementPath.getElementPath());

        // Act: pop the last element.
        elementPath.pop();

        // Assert: the path should now be "root/child".
        assertEquals("root/child", elementPath.getElementPath());

        // The internal list representation should contain exactly two elements.
        List<String> asList = elementPath.getElementPathAsList();
        assertEquals(2, asList.size());
        assertEquals("root", asList.get(0));
        assertEquals("child", asList.get(1));

        // Act: pop again to remove "child".
        elementPath.pop();

        // Assert: only "root" should remain.
        assertEquals("root", elementPath.getElementPath());
        asList = elementPath.getElementPathAsList();
        assertEquals(1, asList.size());
        assertEquals("root", asList.get(0));

        // Act: pop the final element.
        elementPath.pop();

        // Assert: the path should be empty (empty string) and the list empty.
        assertEquals("", elementPath.getElementPath());
        asList = elementPath.getElementPathAsList();
        assertTrue(asList.isEmpty());
    }
}
