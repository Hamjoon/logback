package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_pop_6_STest {

    @Test
    public void testPop() {
        // Arrange: create a fresh ElementPath and push a hierarchy of elements.
        ElementPath elementPath = new ElementPath();
        elementPath.push("root");
        elementPath.push("child");
        elementPath.push("grandchild");

        // Verify the initial path reflects all pushes.
        assertEquals("root/child/grandchild", elementPath.getElementPath());

        // Act & Assert: pop the last element and verify the path is updated.
        elementPath.pop();
        assertEquals("root/child", elementPath.getElementPath());

        // Pop again and verify.
        elementPath.pop();
        assertEquals("root", elementPath.getElementPath());

        // Pop the final element; the path should become empty (empty string).
        elementPath.pop();
        assertEquals("", elementPath.getElementPath());

        // Popping when the path is already empty should leave it unchanged
        // and must not throw an exception.
        elementPath.pop();
        assertEquals("", elementPath.getElementPath());
    }
}
