package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_peekLast_7_STest {

    @Test
    public void testPeekLast() {
        ElementPath path = new ElementPath();

        // Empty path should return null
        assertNull("peekLast on an empty ElementPath must return null", path.peekLast());

        // Add first element and verify
        path.push("root");
        assertEquals("peekLast should return the only element after push", "root", path.peekLast());

        // Add second element and verify the last one is returned
        path.push("child");
        assertEquals("peekLast should return the most recently pushed element", "child", path.peekLast());

        // Remove last element and verify the previous one becomes last
        path.pop();
        assertEquals("After popping the last element, peekLast should return the previous one", "root", path.peekLast());

        // Remove the final element and verify the path is empty again
        path.pop();
        assertNull("After popping all elements, peekLast must return null", path.peekLast());
    }
}
