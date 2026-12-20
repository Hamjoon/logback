package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link ElementPath#toString()}.
 */
public class ElementPath_toString_10_STest {

    @Test
    public void testToString() {
        // Create a fresh ElementPath and build a simple hierarchy a/b/c
        ElementPath path = new ElementPath();
        path.push("a");
        path.push("b");
        path.push("c");

        // The string representation should contain the three elements in the format used by ElementPath.
        // In Logback this is "[a][b][c]".
        assertEquals("[a][b][c]", path.toString());

        // Remove the last element and verify the representation updates accordingly.
        path.pop();
        assertEquals("[a][b]", path.toString());

        // Pop again to leave only the root element.
        path.pop();
        assertEquals("[a]", path.toString());

        // Finally, pop the last element – the path should become empty (empty string).
        path.pop();
        assertEquals("", path.toString());
    }
}
