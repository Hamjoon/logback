package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.*;

public class Node_getValue_2_STest {

    @Test
    public void testGetValue() {
        // Normal non‑null value
        String expected = "testValue";
        Node node = new Node(1, expected);
        assertEquals("The value returned by getValue() should match the constructor argument", 
                     expected, node.getValue());

        // Null value handling
        Node nullNode = new Node(2, null);
        assertNull("getValue() should return null when the node was constructed with a null value", 
                   nullNode.getValue());
    }
}
