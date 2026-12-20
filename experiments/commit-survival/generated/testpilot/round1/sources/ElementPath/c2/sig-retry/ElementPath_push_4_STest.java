package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_push_4_STest {

    @Test
    public void testPush() {
        // Create a fresh ElementPath instance.
        ElementPath path = new ElementPath();

        // The freshly created path should be empty (its string representation is "[]").
        assertEquals("Initial path should be empty", "[]", path.toString());

        // Push the first element and verify the representation.
        path.push("root");
        assertEquals("After pushing 'root'", "[root]", path.toString());

        // Push a second element and verify the hierarchical representation.
        path.push("child");
        assertEquals("After pushing 'child'", "[root, child]", path.toString());

        // Push a third element and verify the full path.
        path.push("leaf");
        assertEquals("After pushing 'leaf'", "[root, child, leaf]", path.toString());
    }
}
