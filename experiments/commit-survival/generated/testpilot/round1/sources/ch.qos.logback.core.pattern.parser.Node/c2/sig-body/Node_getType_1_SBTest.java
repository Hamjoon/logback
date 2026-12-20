package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.*;

public class Node_getType_1_SBTest {

    @Test
    public void testGetType() {
        // Arrange: create a Node with a known type value
        int expectedType = 42;
        Node node = new Node(expectedType);

        // Act: retrieve the type via the getter
        int actualType = node.getType();

        // Assert: the returned type must match the one supplied to the constructor
        assertEquals("Node.getType() should return the type set by the constructor",
                     expectedType, actualType);
    }
}
