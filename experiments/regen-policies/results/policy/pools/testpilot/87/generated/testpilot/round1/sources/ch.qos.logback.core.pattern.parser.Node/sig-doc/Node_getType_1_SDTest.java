package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_getType_1_SDTest {

    @Test
    public void testGetType() {
        // Arrange: create a Node with a known type value
        int expectedType = 42;
        Node node = new Node(expectedType);

        // Act: retrieve the type via the getter
        int actualType = node.getType();

        // Assert: the returned type must match the one supplied at construction
        assertEquals("Node#getType() should return the type set in the constructor",
                     expectedType, actualType);
    }
}
