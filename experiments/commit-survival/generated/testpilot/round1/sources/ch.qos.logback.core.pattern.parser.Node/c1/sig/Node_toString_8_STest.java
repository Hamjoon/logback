package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test class for {@link Node#toString()}.
 */
public class Node_toString_8_STest {

    @Test
    public void testToString() {
        // Create a parent node with a specific type and value
        Node parent = new Node(10, "parent");

        // Create a child node and attach it to the parent
        Node child = new Node(20, "child");
        parent.addChild(child);

        // Obtain the string representation
        String result = parent.toString();

        // Verify that the representation contains the parent's type and value
        assertThat(result, Matchers.containsString("type=10"));
        assertThat(result, Matchers.containsString("value='parent'"));

        // Verify that the representation also contains the child's type and value
        // (the child is rendered via its own toString inside the parent's output)
        assertThat(result, Matchers.containsString("type=20"));
        assertThat(result, Matchers.containsString("value='child'"));

        // Basic sanity check: the string should start with the class name or a recognizable prefix
        assertTrue("toString should start with Node", result.startsWith("Node"));
    }
}
