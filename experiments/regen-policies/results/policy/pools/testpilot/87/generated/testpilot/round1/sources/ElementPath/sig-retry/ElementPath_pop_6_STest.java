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
        // Create a fresh ElementPath instance
        ElementPath ep = new ElementPath();

        // Initially the path must be empty
        List<String> path = ep.getCopyOfList();
        assertTrue("Path should start empty", path.isEmpty());

        // Push three elements
        ep.push("first");
        ep.push("second");
        ep.push("third");

        // Verify that three elements are stored in the correct order
        path = ep.getCopyOfList();
        assertEquals("Path should contain three elements after pushes", 3, path.size());
        assertEquals("first", path.get(0));
        assertEquals("second", path.get(1));
        assertEquals("third", path.get(2));

        // Pop the last element
        ep.pop();

        // After pop the size must be reduced and the last element must be "second"
        path = ep.getCopyOfList();
        assertEquals("Path should contain two elements after one pop", 2, path.size());
        assertEquals("second", path.get(path.size() - 1));

        // Pop the remaining elements
        ep.pop(); // removes "second"
        ep.pop(); // removes "first"

        // The list should now be empty
        path = ep.getCopyOfList();
        assertTrue("Path should be empty after popping all elements", path.isEmpty());

        // Popping an already empty path must not throw and must leave the list empty
        ep.pop(); // should be a no‑op
        path = ep.getCopyOfList();
        assertTrue("Path should remain empty after popping an empty path", path.isEmpty());
    }
}
