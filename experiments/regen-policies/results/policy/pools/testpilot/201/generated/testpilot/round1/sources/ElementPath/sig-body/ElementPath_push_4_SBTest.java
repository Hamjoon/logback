package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_push_4_SBTest {

    @Test
    public void testPush() {
        // Create a fresh ElementPath instance
        ElementPath elementPath = new ElementPath();

        // Initially the path should be empty
        assertEquals("", elementPath.getPath());

        // Push the first element and verify the path
        elementPath.push("first");
        assertEquals("first", elementPath.getPath());

        // Push a second element and verify the combined path
        elementPath.push("second");
        assertEquals("first/second", elementPath.getPath());

        // Push a third element and verify again
        elementPath.push("third");
        assertEquals("first/second/third", elementPath.getPath());

        // Verify that the internal list size matches the number of pushes
        // (ElementPath does not expose the list directly, but we can pop and count)
        assertEquals("third", elementPath.pop());
        assertEquals("second", elementPath.pop());
        assertEquals("first", elementPath.pop());

        // After popping all elements the path should be empty again
        assertEquals("", elementPath.getPath());
    }
}
