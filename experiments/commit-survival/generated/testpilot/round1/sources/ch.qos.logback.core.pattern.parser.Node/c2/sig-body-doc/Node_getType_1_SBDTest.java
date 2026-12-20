package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_getType_1_SBDTest {

    @Test
    public void testGetType() {
        // Arrange: create a concrete instance of the (possibly abstract) Node class
        // using an anonymous subclass, supplying a known type value via the protected constructor.
        final int expectedType = 42;
        Node node = new Node(expectedType) {
            // No additional behaviour needed for this test.
        };

        // Act: retrieve the type from the node.
        int actualType = node.getType();

        // Assert: the returned type must match the value supplied at construction time.
        assertEquals("Node#getType() should return the type set in the constructor", expectedType, actualType);
    }
}
