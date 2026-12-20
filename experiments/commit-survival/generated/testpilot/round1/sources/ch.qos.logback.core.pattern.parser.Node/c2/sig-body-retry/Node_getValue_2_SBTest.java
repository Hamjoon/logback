package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_getValue_2_SBTest {

    @Test
    public void testGetValue() {
        // Node with a non‑null value
        Node nodeWithValue = new Node(1, "expectedValue");
        assertEquals(
                "The value returned by getValue() should match the constructor argument",
                "expectedValue",
                nodeWithValue.getValue());

        // Node with a null value
        Node nodeWithNull = new Node(2, null);
        assertNull(
                "getValue() should return null when the node was constructed with a null value",
                nodeWithNull.getValue());
    }
}
