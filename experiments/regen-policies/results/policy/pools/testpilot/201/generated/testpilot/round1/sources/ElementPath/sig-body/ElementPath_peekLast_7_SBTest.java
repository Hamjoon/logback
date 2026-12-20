package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_peekLast_7_SBTest {

    @Test
    public void testPeekLast() {
        // Create a fresh ElementPath instance
        ElementPath path = new ElementPath();

        // When the path is empty, peekLast() should return null
        assertNull("peekLast() should return null for an empty ElementPath", path.peekLast());

        // Add a single element and verify that peekLast() returns it
        path.addLast("first");
        assertEquals("peekLast() should return the only element present", "first", path.peekLast());

        // Add another element and verify that peekLast() now returns the newly added element
        path.addLast("second");
        assertEquals("peekLast() should return the most recently added element", "second", path.peekLast());

        // Remove the last element using the public API and verify the new last element
        path.removeLast();
        assertEquals("After removing the last element, peekLast() should return the previous one", "first", path.peekLast());

        // Clear the path completely and verify that peekLast() returns null again
        path.removeFirst(); // removes the remaining "first"
        assertNull("peekLast() should return null after all elements are removed", path.peekLast());
    }
}
