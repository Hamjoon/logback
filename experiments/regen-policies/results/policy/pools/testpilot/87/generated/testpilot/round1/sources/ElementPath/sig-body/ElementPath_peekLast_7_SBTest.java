package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_peekLast_7_SBTest {

    @Test
    public void testPeekLast() {
        // Create a fresh ElementPath instance
        ElementPath path = new ElementPath();

        // When the path is empty, peekLast() must return null
        assertNull("peekLast() should return null for an empty ElementPath", path.peekLast());

        // Populate the path with a few elements
        path.addFirst("root");
        path.addLast("child1");
        path.addLast("child2");

        // The last element added should be returned by peekLast()
        assertEquals("peekLast() should return the most recently added element",
                "child2", path.peekLast());

        // Remove the last element and verify peekLast() updates accordingly
        path.popLast(); // removes "child2"
        assertEquals("After popping, peekLast() should return the new last element",
                "child1", path.peekLast());

        // Remove all elements and verify that peekLast() goes back to null
        path.popLast(); // removes "child1"
        path.popFirst(); // removes "root"
        assertNull("After removing all elements, peekLast() should return null again",
                path.peekLast());
    }
}
