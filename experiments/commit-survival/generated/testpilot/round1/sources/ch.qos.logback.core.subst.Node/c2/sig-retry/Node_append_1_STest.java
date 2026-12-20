package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Node#append(Node)}.
 *
 * The {@code Node} class is abstract, therefore a minimal concrete
 * implementation is provided as a static inner class. The test verifies
 * that after calling {@code append} the internal {@code next} reference
 * of the original node points to the newly appended node.
 */
public class Node_append_1_STest {

    /**
     * Minimal concrete {@link Node} implementation required for testing.
     */
    private static class SimpleNode extends Node {
        private final String name;

        SimpleNode(String name) {
            // Node requires a Type and a value; we can use any type (e.g., LITERAL) and a null value.
            super(Node.Type.LITERAL, null);
            this.name = name;
        }

        @Override
        public void writeTo(StringBuilder sb) {
            sb.append(name);
        }
    }

    @Test
    public void testAppend() throws Exception {
        // Arrange: create two distinct nodes
        SimpleNode first = new SimpleNode("first");
        SimpleNode second = new SimpleNode("second");

        // Act: append the second node to the first
        first.append(second);

        // Assert: the private 'next' field of the first node now references the second node
        Field nextField = Node.class.getDeclaredField("next");
        nextField.setAccessible(true);
        Node nextNode = (Node) nextField.get(first);
        assertSame("The 'next' reference should point to the appended node", second, nextNode);
    }
}
