package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_getType_1_SBTest {

    @Test
    public void testGetType() {
        // Arrange: create a concrete instance of the abstract Node class with a known type.
        final int expectedType = 123;
        Node node = new Node(expectedType) {
            // No additional behavior needed for this test.
        };

        // Act: retrieve the type via the getter.
        int actualType = node.getType();

        // Assert: the returned type should match the one supplied to the constructor.
        assertEquals("Node#getType() should return the type set in the constructor", expectedType, actualType);
    }
}
