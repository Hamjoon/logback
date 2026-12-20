package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.*;

public class Node_getValue_2_STest {

    @Test
    public void testGetValue() {
        // value is a non‑null String
        Node stringNode = new Node("hello") {};
        assertEquals("hello", stringNode.getValue());

        // value is null
        Node nullNode = new Node(null) {};
        assertNull(nullNode.getValue());

        // value is an Integer (any Object type should be returned unchanged)
        Node intNode = new Node(42) {};
        assertEquals(42, intNode.getValue());
    }
}
