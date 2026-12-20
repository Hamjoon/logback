package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_getValue_2_SBTest {

    @Test
    public void testGetValue() {
        // Node constructed with an explicit value
        Node nodeWithValue = new Node(1, "expectedValue");
        nodeWithValue.setToken("token");
        assertEquals("expectedValue", nodeWithValue.getValue());

        // Node constructed without a value should return null
        Node nodeWithoutValue = new Node(2);
        nodeWithoutValue.setToken("anotherToken");
        assertNull(nodeWithoutValue.getValue());

        // Node with a non‑String value should return the same instance
        Integer intValue = 42;
        Node nodeWithInteger = new Node(3, intValue);
        nodeWithInteger.setToken("intToken");
        assertSame(intValue, nodeWithInteger.getValue());
    }
}
