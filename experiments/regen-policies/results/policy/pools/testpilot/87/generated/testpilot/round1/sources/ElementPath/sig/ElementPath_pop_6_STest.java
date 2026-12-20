package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.lang.reflect.Field;

/**
 * Tests for {@link ElementPath#pop()}.
 */
public class ElementPath_pop_6_STest {

    @Test
    public void testPop() throws Exception {
        // Create a fresh ElementPath instance
        ElementPath ep = new ElementPath();

        // Use reflection to obtain the internal list that stores the path elements
        Field pathField = ElementPath.class.getDeclaredField("elementPath");
        pathField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> internalList = (List<String>) pathField.get(ep);

        // Initially the list must be empty
        assertTrue("Path should start empty", internalList.isEmpty());

        // Push three elements
        ep.push("first");
        ep.push("second");
        ep.push("third");

        // Verify that three elements are stored
        assertEquals("Path should contain three elements after pushes", 3, internalList.size());
        assertEquals("first", internalList.get(0));
        assertEquals("second", internalList.get(1));
        assertEquals("third", internalList.get(2));

        // Pop the last element
        ep.pop();

        // After pop the size must be reduced and the last element must be "second"
        assertEquals("Path should contain two elements after one pop", 2, internalList.size());
        assertEquals("second", internalList.get(internalList.size() - 1));

        // Pop the remaining elements
        ep.pop(); // removes "second"
        ep.pop(); // removes "first"

        // The list should now be empty
        assertTrue("Path should be empty after popping all elements", internalList.isEmpty());

        // Popping an already empty path must not throw and must leave the list empty
        ep.pop(); // should be a no‑op
        assertTrue("Path should remain empty after popping an empty path", internalList.isEmpty());
    }
}
