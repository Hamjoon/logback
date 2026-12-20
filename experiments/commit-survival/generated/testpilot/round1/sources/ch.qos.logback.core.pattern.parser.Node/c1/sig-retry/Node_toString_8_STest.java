package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test class for {@link Node#toString()}.
 *
 * This test verifies that the {@code toString()} implementation of {@link Node}
 * correctly includes the node's type and value in its textual representation.
 *
 * The original test attempted to add a child node via a non‑existent
 * {@code addChild(Node)} method, which caused a compilation error. The test has
 * been simplified to focus on the behaviour that is guaranteed by the public
 * API of {@link Node}.
 */
public class Node_toString_8_STest {

    @Test
    public void testToString_containsTypeAndValue() {
        // Create a node with a specific type and value
        Node node = new Node(10, "parent");

        // Obtain the string representation
        String result = node.toString();

        // Verify that the representation contains the node's type and value
        assertThat(result, Matchers.containsString("type=10"));
        assertThat(result, Matchers.containsString("value='parent'"));

        // Basic sanity check: the string should start with the class name or a recognizable prefix
        assertTrue("toString should start with Node", result.startsWith("Node"));
    }
}
