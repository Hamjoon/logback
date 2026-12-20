package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_size_8_SBTest {

    @Test
    public void testSize() {
        // Create a fresh ElementPath instance
        ElementPath path = new ElementPath();

        // Initially the size must be zero
        assertEquals("Initial size should be 0", 0, path.size());

        // Add first element and verify size increments
        path.push("root");
        assertEquals("Size after adding one element should be 1", 1, path.size());

        // Add second element and verify size increments again
        path.push("child");
        assertEquals("Size after adding second element should be 2", 2, path.size());

        // Remove the last element and verify size decrements
        path.pop();
        assertEquals("Size after removing last element should be 1", 1, path.size());

        // Remove the remaining element and verify size returns to zero
        path.pop();
        assertEquals("Size after removing all elements should be 0", 0, path.size());
    }
}
