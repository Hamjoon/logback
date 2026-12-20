package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_getNext_3_STest {

    /**
     * Simple concrete implementation of the abstract {@link Node} class.
     * Only the {@code accept} method is required for instantiation.
     */
    private static class SimpleNode extends Node {
        SimpleNode() {
            super();
        }

        @Override
        public void accept(ParserVisitor visitor) {
            // No‑op for testing purposes
        }
    }

    @Test
    public void testGetNext() {
        // Arrange: create two distinct nodes
        Node first = new SimpleNode();
        Node second = new SimpleNode();

        // Act & Assert: initially the next reference must be null
        assertNull("Initially, getNext() should return null", first.getNext());

        // Set the next node and verify the getter returns the exact instance
        first.setNext(second);
        assertSame("After setNext(), getNext() should return the same instance that was set",
                second, first.getNext());

        // Changing the next reference to another node should be reflected as well
        Node third = new SimpleNode();
        first.setNext(third);
        assertSame("Subsequent setNext() calls must update the reference", third, first.getNext());
    }
}
