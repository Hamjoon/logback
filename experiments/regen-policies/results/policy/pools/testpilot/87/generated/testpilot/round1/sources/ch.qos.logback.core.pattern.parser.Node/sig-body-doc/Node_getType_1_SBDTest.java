package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_getType_1_SBDTest {

    @Test
    public void testGetType() {
        // Choose an arbitrary type value
        int expectedType = 12345;

        // Node has a public constructor that accepts the type
        Node node = new Node(expectedType);

        // Verify that getType() returns the value supplied to the constructor
        assertEquals("Node#getType should return the type set via the constructor",
                     expectedType, node.getType());
    }
}
