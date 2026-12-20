package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_toString_8_SBTest {

    @Test
    public void testToString() {
        // Create a node of type LITERAL with a specific value
        Node first = new Node(Node.LITERAL, "first");
        // Create a second node that will be linked as the next node
        Node second = new Node(Node.LITERAL, "second");
        // Link the nodes
        first.setNext(second);
        // The toString() implementation should render both nodes consecutively,
        // separated by the arrow that Node.toString() inserts between linked nodes.
        String actual = first.toString();
        // Expected format: LITERAL(value) for each node, concatenated with " -> "
        String expected = "LITERAL(first) -> LITERAL(second)";
        assertEquals(expected, actual);
    }
}
