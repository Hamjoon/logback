package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Node#setNext(Node)}.
 */
public class Node_setNext_5_STest {

    /**
     * A minimal concrete implementation of {@link Node} required for testing.
     * The appropriate super‑constructor is invoked with {@code null} arguments
     * because the actual values are irrelevant for the {@code setNext} behaviour.
     */
    private static class DummyNode extends Node {
        DummyNode() {
            // Node has constructors Node(Type, Object) and Node(Type, Object, Object).
            // Passing {@code null} for the required parameters is sufficient for the test.
            super(null, null);
        }

        @Override
        public void evaluate(StringBuilder sbuf, String... args) {
            // No‑op for test purposes.
        }
    }

    @Test
    public void testSetNext() throws Exception {
        // Arrange: create two distinct nodes.
        DummyNode first = new DummyNode();
        DummyNode second = new DummyNode();

        // Act: set the next node.
        first.setNext(second);

        // Assert: the private 'next' field now references the second node.
        Field nextField = Node.class.getDeclaredField("next");
        nextField.setAccessible(true);
        Object nextValue = nextField.get(first);
        assertSame("setNext should store the supplied node", second, nextValue);

        // Act: clear the next reference by passing null.
        first.setNext(null);

        // Assert: the 'next' field is now null.
        Object clearedValue = nextField.get(first);
        assertNull("setNext(null) should clear the stored reference", clearedValue);
    }
}
