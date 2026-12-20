package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_peekLast_7_SBTest {

    @Test
    public void testPeekLast() {
        // Create a fresh ElementPath instance – it should be empty.
        ElementPath elementPath = new ElementPath();

        // When the path is empty, peekLast() must return null.
        assertNull("peekLast() should return null for an empty ElementPath", elementPath.peekLast());

        // Add a single element and verify that peekLast() returns it.
        elementPath.add("root");
        assertEquals("peekLast() should return the only element added", "root", elementPath.peekLast());

        // Add another element and verify that peekLast() now returns the newly added one.
        elementPath.add("child");
        assertEquals("peekLast() should return the last element added", "child", elementPath.peekLast());

        // Remove the last element using the public API and check that peekLast() falls back to the previous one.
        elementPath.removeLast();
        assertEquals("After removing the last element, peekLast() should return the previous element",
                "root", elementPath.peekLast());

        // Finally, clear the path completely and ensure peekLast() again returns null.
        elementPath.removeLast(); // removes "root"
        assertNull("After clearing all elements, peekLast() should return null again", elementPath.peekLast());
    }
}
