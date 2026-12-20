package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_append_1_STest {

    /**
     * Simple concrete {@link Node} implementation used only for linking tests.
     */
    private static class TestNode extends Node {
        private final String id;

        TestNode(String id) {
            this.id = id;
        }

        @Override
        public String toString() {
            return "TestNode{" + id + '}';
        }

        // The abstract evaluate method from Node is not needed for this test,
        // so we provide a no‑op implementation.
        @Override
        public void evaluate(StringBuilder sbuf, java.util.Map<String, String> properties) {
            // no‑op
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
