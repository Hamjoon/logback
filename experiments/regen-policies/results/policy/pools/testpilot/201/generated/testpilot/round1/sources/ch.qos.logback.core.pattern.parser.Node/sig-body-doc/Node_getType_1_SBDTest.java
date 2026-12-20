package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.*;

public class Node_getType_1_SBDTest {

    @Test
    public void testGetType() {
        // Choose an arbitrary, non‑default value for the type
        int expectedType = 7;

        // Node has a public constructor that accepts the type value.
        // The constructor stores the value in the internal 'type' field,
        // which is returned by getType().
        Node node = new Node(expectedType);

        // Verify that getType() returns exactly the value supplied to the constructor.
        assertEquals("Node#getType should return the type set via constructor",
                     expectedType, node.getType());
    }
}
