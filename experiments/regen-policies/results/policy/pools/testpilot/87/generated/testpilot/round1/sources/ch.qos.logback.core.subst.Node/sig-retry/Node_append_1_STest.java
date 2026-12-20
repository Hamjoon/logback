package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for the {@link Node#append(Node)} method.
 *
 * <p>The original test failed because {@link Node} does not have a no‑arg
 * constructor and the required accessor methods are defined in the base class.
 * This fixed version supplies a concrete {@code TestNode} implementation that
 * calls the appropriate {@code Node} constructor and uses the public
 * {@code getNext()} / {@code getPrevious()} accessors.</p>
 */
public class Node_append_1_STest {

    /**
     * Simple concrete {@link Node} implementation used only for linking tests.
     */
    private static class TestNode extends Node {
        private final String id;

        TestNode(String id) {
            // The concrete Node constructor expects a type and a value.
            // We use {@code Type.LITERAL} as a generic placeholder.
            super(Node.Type.LITERAL, id);
            this.id = id;
        }

        @Override
        public void evaluate(StringBuilder sbuf,
                             java.util.Map<String, String> properties) {
            // No‑op – evaluation is irrelevant for the linking tests.
        }

        @Override
        public String toString() {
            return "TestNode{" + id + '}';
        }
    }

    @Test
    public void testAppend() {
        // create a small chain of nodes
        TestNode head = new TestNode("head");
        TestNode first = new TestNode("first");
        TestNode second = new TestNode("second");

        // append the first node and verify bi‑directional links
        head.append(first);
        assertSame("head.next should be first", first, head.getNext());
        assertSame("first.previous should be head", head, first.getPrevious());

        // append a second node and verify that it is added after the first one
        head.append(second);
        assertSame("first.next should be second", second, first.getNext());
        assertSame("second.previous should be first", first, second.getPrevious());

        // ensure the head still points to the first node
        assertSame("head.next should still be first", first, head.getNext());

        // appending null must be a no‑op and must not disturb the existing chain
        Node oldNext = head.getNext();
        head.append(null);
        assertSame("Appending null must not change head.next", oldNext, head.getNext());
    }
}
