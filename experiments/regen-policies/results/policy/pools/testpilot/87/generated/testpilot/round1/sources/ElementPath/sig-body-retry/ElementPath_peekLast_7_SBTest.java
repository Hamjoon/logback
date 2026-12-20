package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_peekLast_7_SBTest {

    @Test
    public void testPeekLast() {
        // Create a fresh ElementPath instance
        ElementPath path = new ElementPath();

        // When the path is empty, peekLast() must return null
        assertNull("peekLast() should return null for an empty ElementPath", path.peekLast());

        // Populate the path with a few elements using the public API
        path.push("root");      // first element
        path.push("child1");    // second element
        path.push("child2");    // third element (last)

        // The last element added should be returned by peekLast()
        assertEquals("peekLast() should return the most recently added element",
                "child2", path.peekLast());

        // Remove the last element and verify peekLast() updates accordingly
        path.pop(); // removes "child2"
        assertEquals("After popping, peekLast() should return the new last element",
                "child1", path.peekLast());

        // Remove remaining elements and verify that peekLast() goes back to null
        path.pop(); // removes "child1"
        path.pop(); // removes "root"
        assertNull("After removing all elements, peekLast() should return null again",
                path.peekLast());
    }
}
