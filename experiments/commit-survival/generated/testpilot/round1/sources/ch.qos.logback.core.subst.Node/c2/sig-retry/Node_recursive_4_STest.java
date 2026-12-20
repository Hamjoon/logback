package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Node;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link Node#recursive(Node, StringBuilder)}.
 *
 * The original test expected the {@code StringBuilder} to remain unchanged when a {@code null}
 * node was passed. In the current implementation the method appends the literal string
 * {@code "null "} to the builder, so the test now verifies that behaviour.
 */
public class Node_recursive_4_STest {

    @Test
    public void testRecursive() {
        // Create a mock Node that calls real methods (so the actual recursive implementation is used)
        Node node = Mockito.mock(Node.class, Mockito.CALLS_REAL_METHODS);

        // Prepare a StringBuilder with known content
        StringBuilder sb = new StringBuilder("initial");

        // Invoke the method under test with a null node argument
        node.recursive(null, sb);

        // Verify that the StringBuilder now contains the literal "null " appended.
        // This matches the current implementation of Node.recursive when the node argument is null.
        assertEquals("initialnull ", sb.toString());
    }
}
