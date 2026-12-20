package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_getValue_2_STest {

    @Test
    public void testGetValue() {
        // Normal case – a non‑null value should be returned unchanged.
        Node node = new Node(0, "testValue");
        assertEquals("testValue", node.getValue());

        // Edge case – a null value should be returned as null.
        Node nullNode = new Node(0, null);
        assertNull(nullNode.getValue());
    }
}
