package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_push_4_SBTest {

    @Test
    public void testPush() {
        // Create a fresh ElementPath instance
        ElementPath path = new ElementPath();

        // Initially the internal list should be empty
        assertEquals("Initial part list should be empty", 0, path.getPartList().size());

        // Push the first element and verify state
        path.push("root");
        assertEquals("Part list should contain one element after first push", 1, path.getPartList().size());
        assertEquals("First element should be 'root'", "root", path.getPartList().get(0));
        assertEquals("Element path string should reflect the pushed element", "/root", path.getElementPath());

        // Push a second element and verify cumulative state
        path.push("child");
        assertEquals("Part list should contain two elements after second push", 2, path.getPartList().size());
        assertEquals("Second element should be 'child'", "child", path.getPartList().get(1));
        assertEquals("Element path string should reflect both pushed elements", "/root/child", path.getElementPath());
    }
}
