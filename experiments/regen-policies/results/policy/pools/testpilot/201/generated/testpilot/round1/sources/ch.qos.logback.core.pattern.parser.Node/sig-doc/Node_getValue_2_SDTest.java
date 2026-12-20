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

        // Change the value using the setter and verify that getValue() reflects the change
        node.setValue("updatedValue");
        assertEquals("updatedValue", node.getValue());
    }
}
