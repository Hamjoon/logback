package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_getValue_2_SDTest {

    @Test
    public void testGetValue() {
        // LiteralNode is a static inner class of Node that stores a literal value.
        Node.LiteralNode nodeWithValue = new Node.LiteralNode("testValue");
        assertEquals("The value returned by getValue() should match the constructor argument",
                     "testValue", nodeWithValue.getValue());

        // Verify that a node constructed with a null literal correctly returns null.
        Node.LiteralNode nodeWithNull = new Node.LiteralNode(null);
        assertNull("getValue() should return null when the node was created with a null literal",
                   nodeWithNull.getValue());
    }
}
