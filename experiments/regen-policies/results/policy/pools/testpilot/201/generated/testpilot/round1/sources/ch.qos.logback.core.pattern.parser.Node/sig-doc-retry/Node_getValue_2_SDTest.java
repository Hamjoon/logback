package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_getValue_2_SDTest {

    @Test
    public void testGetValue() {
        // Create a Node with a known value
        Node node = new Node(Node.LITERAL, "initialValue");

        // Verify that getValue() returns the value supplied to the constructor
        assertEquals("initialValue", node.getValue());

        // Node does not provide a public setter for the value, so we verify that
        // a new Node can be created with a different value.
        Node anotherNode = new Node(Node.LITERAL, "updatedValue");
        assertEquals("updatedValue", anotherNode.getValue());
    }
}
