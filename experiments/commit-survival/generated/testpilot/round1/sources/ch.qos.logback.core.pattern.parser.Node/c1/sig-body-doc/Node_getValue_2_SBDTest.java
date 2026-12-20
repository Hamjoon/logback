package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_getValue_2_SBDTest {

    @Test
    public void testGetValue() {
        // Node with a non‑null value
        Node nodeWithValue = new Node(1, "expectedValue");
        assertEquals("The value returned by getValue() should match the value supplied to the constructor",
                     "expectedValue", nodeWithValue.getValue());

        // Node with a null value
        Node nodeWithNull = new Node(2, null);
        assertNull("The value returned by getValue() should be null when the node is constructed with a null value",
                   nodeWithNull.getValue());
    }
}
