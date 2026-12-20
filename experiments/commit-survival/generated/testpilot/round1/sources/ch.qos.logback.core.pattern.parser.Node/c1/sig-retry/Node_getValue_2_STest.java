package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_getValue_2_STest {

    @Test
    public void testGetValue() {
        // 1. Node created with the no‑value constructor should return null
        Node nodeWithoutValue = new Node(0);
        assertNull("Default value should be null", nodeWithoutValue.getValue());

        // 2. Node created with a non‑null value should return that value
        String expected = "testValue";
        Node nodeWithValue = new Node(0, expected);
        assertEquals("getValue should return the value supplied via constructor",
                     expected, nodeWithValue.getValue());

        // 3. Node created with an explicit null value should also return null
        Node nodeWithNull = new Node(0, null);
        assertNull("getValue should return null when the node is constructed with null",
                   nodeWithNull.getValue());
    }
}
