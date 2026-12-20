package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Node#setNext(Node)}.
 */
public class Node_setNext_4_STest {

    /**
     * Minimal concrete {@link Node} implementation used only for testing.
     */
    private static class SimpleNode extends Node {
        private final String name;

        SimpleNode(String name) {
            this.name = name;
        }

        @Override
        public void accept(NodeVisitor visitor) {
            // No‑op for test purposes
        }

        @Override
        public String toString() {
            return name;
        }
    }

    @Test
    public void testSetNext() {
        // create two distinct nodes
        Node first = new SimpleNode("first");
        Node second = new SimpleNode("second");

        // initially the next reference should be null
        assertNull("Initial next should be null", first.getNext());

        // set the next node and verify the link
        first.setNext(second);
        assertThat("After setNext, getNext should return the same instance",
                first.getNext(), Matchers.sameInstance(second));

        // the second node's next should still be null (no side‑effects)
        assertNull("Second node's next should remain null", second.getNext());

        // setting next to null should clear the reference
        first.setNext(null);
        assertNull("After clearing, next should be null again", first.getNext());
    }
}
