package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_push_4_SBTest {

    @Test
    public void testPush() {
        // Create a fresh ElementPath instance
        ElementPath path = new ElementPath();

        // Initially the internal parts list should be empty
        assertEquals("Initial parts list should be empty", 0, path.getParts().size());

        // Push the first element and verify state
        path.push("root");
        assertEquals("Parts list should contain one element after first push", 1, path.getParts().size());
        assertEquals("First element should be 'root'", "root", path.getParts().get(0));
        assertEquals("Element path string should reflect the pushed element", "/root", path.toString());

        // Push a second element and verify cumulative state
        path.push("child");
        assertEquals("Parts list should contain two elements after second push", 2, path.getParts().size());
        assertEquals("Second element should be 'child'", "child", path.getParts().get(1));
        assertEquals("Element path string should reflect both pushed elements", "/root/child", path.toString());
    }
}
