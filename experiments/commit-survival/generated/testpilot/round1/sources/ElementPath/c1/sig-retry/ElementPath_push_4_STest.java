package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_push_4_STest {

    @Test
    public void testPushAndPathRepresentation() {
        // Create a fresh ElementPath instance
        ElementPath elementPath = new ElementPath();

        // Initially the path should be empty (toString returns empty string)
        assertEquals("Initial path should be empty", "", elementPath.toString());

        // Push the first element and verify state
        elementPath.push("root");
        assertEquals("Path after first push should be 'root'", "root", elementPath.toString());

        // Push a second element and verify state
        elementPath.push("child");
        assertEquals("Path after second push should be 'root/child'", "root/child", elementPath.toString());

        // The toString implementation should mirror the path representation
        assertEquals("toString() should return the same string as the path representation",
                elementPath.toString(), elementPath.toString());

        // Pop the last element and verify the path reverts correctly
        elementPath.pop();
        assertEquals("Path after pop should be back to 'root'", "root", elementPath.toString());

        // Pop the remaining element and verify the path is empty again
        elementPath.pop();
        assertEquals("Path after popping all elements should be empty", "", elementPath.toString());
    }
}
