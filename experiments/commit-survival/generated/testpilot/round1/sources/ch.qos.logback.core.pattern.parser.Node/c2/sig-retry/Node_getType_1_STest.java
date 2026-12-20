package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_getType_1_STest {

    /**
     * Simple concrete subclass of {@link Node} that forwards the {@code type}
     * to the appropriate {@link Node} constructor.  The {@code getValue()}
     * method is not relevant for this test, so it returns {@code null}.
     */
    private static class DummyNode extends Node {
        DummyNode(int type) {
            // Use the protected constructor of {@link Node} that accepts the type.
            super(type);
        }

        @Override
        public String getValue() {
            return null;
        }
    }

    @Test
    public void testGetType() {
        // Arrange: create a node with a known type value.
        int expectedType = 1234;
        Node node = new DummyNode(expectedType);

        // Act: retrieve the type via the method under test.
        int actualType = node.getType();

        // Assert: the returned type must match the value supplied to the constructor.
        assertEquals("Node#getType() should return the type set in the constructor",
                     expectedType, actualType);
    }
}
