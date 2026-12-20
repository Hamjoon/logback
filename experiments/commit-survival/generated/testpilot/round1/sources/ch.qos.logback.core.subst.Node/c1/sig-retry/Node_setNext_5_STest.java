package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Test for {@link Node#setNext(Node)}.
 */
public class Node_setNext_5_STest {

    /**
     * Minimal concrete implementation of the abstract {@link Node} class.
     * The constructor forwards dummy values to the appropriate {@code Node}
     * super‑constructor so that the class can be instantiated.
     */
    private static class DummyNode extends Node {

        /** 
         * Calls the two‑argument {@code Node} constructor with a harmless
         * {@link Node.Type} value and a {@code null} payload.
         */
        DummyNode() {
            super(Node.Type.LITERAL, null);
        }

        /**
         * No‑op implementation required by the abstract {@code Node} class.
         */
        @Override
        public void evaluate(StringBuilder sb, Map<String, String> properties) {
            // intentionally left blank – the test only cares about {@code setNext}
        }
    }

    @Test
    public void testSetNext() throws Exception {
        // Arrange: create two distinct nodes.
        Node first = new DummyNode();
        Node second = new DummyNode();

        // Act: set the next node.
        first.setNext(second);

        // Assert: the private 'next' field now references the second node.
        Field nextField = Node.class.getDeclaredField("next");
        nextField.setAccessible(true);
        assertSame("The next node should be the one that was set", second, nextField.get(first));

        // Act: set the next node to null.
        first.setNext(null);

        // Assert: the 'next' field should now be null.
        assertNull("The next node should be null after setting null", nextField.get(first));
    }
}
