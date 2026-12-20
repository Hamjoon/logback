package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.*;

public class Node_getType_1_STest {

    @Test
    public void testGetType() {
        // Arrange: choose an arbitrary type value
        final int expectedType = 12345;

        // Node is not abstract in Logback, but to be safe we instantiate it via an anonymous subclass
        Node node = new Node(expectedType) {};

        // Act: retrieve the type via the getter
        int actualType = node.getType();

        // Assert: the returned type must match the one supplied to the constructor
        assertEquals("Node#getType() should return the type supplied at construction", expectedType, actualType);
    }
}
