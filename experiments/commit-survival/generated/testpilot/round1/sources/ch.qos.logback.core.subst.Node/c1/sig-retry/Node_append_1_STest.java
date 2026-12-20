package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link Node#append(Node)}.
 */
public class Node_append_1_STest {

    /**
     * Minimal concrete implementation of {@link Node} used only for testing the
     * {@code append} behaviour.
     */
    private static class TestNode extends Node {
        private final String name;

        TestNode(String name) {
            // Node has no‑arg constructors; use the protected constructor that
            // accepts a {@code Type} and a value.  For the purpose of this test
            // the type and value are irrelevant, so we pass {@code null}.
            super(null, null);
            this.name = name;
        }

        @Override
        public void evaluate(StringBuilder sbuf, Map<String, String> properties) {
            // No‑op for the test
        }

        @Override
        public Node copy() {
            return new TestNode(this.name);
        }

        @Override
        public String toString() {
            return name;
        }
    }

    @Test
    public void testAppend() throws Exception {
        // create a small chain: root -> n1 -> n2
        TestNode root = new TestNode("root");
        TestNode n1 = new TestNode("n1");
        TestNode n2 = new TestNode("n2");

        // first append
        root.append(n1);

        // use reflection to inspect the private 'next' field of Node
        Field nextField = Node.class.getDeclaredField("next");
        nextField.setAccessible(true);

        // after first append, root.next should be n1
        assertSame("root.next should be n1 after first append", n1, nextField.get(root));

        // second append – should be added after n1
        root.append(n2);

        // verify the chain root -> n1 -> n2
        Node first = (Node) nextField.get(root);
        assertSame("first node after root should be n1", n1, first);

        Node second = (Node) nextField.get(first);
        assertSame("second node after root should be n2", n2, second);

        // n2 should be the tail of the list (its next is null)
        assertNull("n2.next should be null as it is the tail", nextField.get(n2));
    }
}
