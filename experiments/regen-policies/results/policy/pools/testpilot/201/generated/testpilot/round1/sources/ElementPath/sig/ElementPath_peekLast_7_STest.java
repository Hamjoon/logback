package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_peekLast_7_STest {

    @Test
    public void testPeekLast() {
        // Create a fresh ElementPath instance
        ElementPath path = new ElementPath();

        // When the path is empty, peekLast should return null
        assertNull("peekLast on an empty path should be null", path.peekLast());

        // Add a single element and verify peekLast returns it
        path.add("root");
        assertEquals("peekLast should return the only element added", "root", path.peekLast());

        // Add a second element and verify peekLast returns the new last element
        path.add("child");
        assertEquals("peekLast should return the most recently added element", "child", path.peekLast());

        // Remove the last element and verify peekLast now returns the previous one
        path.removeLast();
        assertEquals("After removing, peekLast should return the previous element", "root", path.peekLast());

        // Clean up by removing the remaining element and verify again that it is empty
        path.removeLast();
        assertNull("After removing all elements, peekLast should be null again", path.peekLast());
    }
}
