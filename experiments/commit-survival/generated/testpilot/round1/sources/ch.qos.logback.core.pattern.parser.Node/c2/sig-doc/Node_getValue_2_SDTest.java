package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_getValue_2_SDTest {

    @Test
    public void testGetValue() {
        // LiteralNode is a concrete implementation of Node that stores a literal value.
        LiteralNode nodeWithValue = new LiteralNode("testValue");
        assertEquals("The value returned by getValue() should match the constructor argument",
                     "testValue", nodeWithValue.getValue());

        // Verify that a node constructed with a null literal correctly returns null.
        LiteralNode nodeWithNull = new LiteralNode(null);
        assertNull("getValue() should return null when the node was created with a null literal",
                   nodeWithNull.getValue());
    }
}
