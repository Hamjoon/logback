package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_getValue_2_SBDTest {

    @Test
    public void testGetValue() {
        // Node constructed with an explicit value should return that value
        Node nodeWithValue = new Node(1, "someToken", "expectedValue");
        assertEquals("expectedValue", nodeWithValue.getValue());

        // Node constructed without a value should return null
        Node nodeWithoutValue = new Node(2, "otherToken");
        assertNull(nodeWithoutValue.getValue());
    }
}
