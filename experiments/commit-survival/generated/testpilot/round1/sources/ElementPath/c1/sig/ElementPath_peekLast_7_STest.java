package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_peekLast_7_STest {

    @Test
    public void testPeekLast() {
        // Create a fresh ElementPath instance
        ElementPath elementPath = new ElementPath();

        // When the path is empty, peekLast should return null
        assertNull("peekLast on an empty path should return null", elementPath.peekLast());

        // Push a single element and verify peekLast returns it
        elementPath.push("root");
        assertEquals("peekLast should return the only element after one push", "root", elementPath.peekLast());

        // Push another element and verify peekLast returns the newly added one
        elementPath.push("child");
        assertEquals("peekLast should return the last pushed element", "child", elementPath.peekLast());

        // Pop the last element and verify peekLast now returns the previous one
        elementPath.pop();
        assertEquals("After popping, peekLast should return the previous element", "root", elementPath.peekLast());

        // Pop the remaining element; the path becomes empty again
        elementPath.pop();
        assertNull("After removing all elements, peekLast should return null again", elementPath.peekLast());

        // Ensure that calling peekLast does not modify the internal state
        elementPath.push("a");
        elementPath.push("b");
        String before = elementPath.peekLast(); // should be "b"
        elementPath.peekLast(); // call again
        assertEquals("peekLast should be idempotent and not alter the path", before, elementPath.peekLast());
    }
}
