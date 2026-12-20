package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_push_4_STest {

    @Test
    public void testPush() {
        // Create a fresh ElementPath instance
        ElementPath elementPath = new ElementPath();

        // Initially the path should be empty
        assertEquals("Initial depth should be 0", 0, elementPath.getDepth());
        assertEquals("Initial path should be empty", "", elementPath.getPath());

        // Push the first element and verify state
        elementPath.push("root");
        assertEquals("Depth after first push should be 1", 1, elementPath.getDepth());
        assertEquals("Path after first push should be 'root'", "root", elementPath.getPath());

        // Push a second element and verify state
        elementPath.push("child");
        assertEquals("Depth after second push should be 2", 2, elementPath.getDepth());
        assertEquals("Path after second push should be 'root/child'", "root/child", elementPath.getPath());

        // The toString implementation should mirror getPath()
        assertEquals("toString() should return the same string as getPath()", elementPath.getPath(), elementPath.toString());
    }
}
