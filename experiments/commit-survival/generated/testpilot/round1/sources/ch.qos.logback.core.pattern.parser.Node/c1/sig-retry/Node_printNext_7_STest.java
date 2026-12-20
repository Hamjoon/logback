package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link Node#printNext()}.
 */
public class Node_printNext_7_STest {

    /**
     * Simple concrete implementation of {@link Node} for testing purposes.
     */
    private static class SimpleNode extends Node {
        private final String printed;

        SimpleNode(String printed) {
            this.printed = printed;
        }

        @Override
        public String print() {
            return printed;
        }
    }

    @Test
    public void testPrintNext() throws Exception {
        // -----------------------------------------------------------------
        // Scenario 1: the node has a non‑null next node.
        // -----------------------------------------------------------------
        SimpleNode nextNode = new SimpleNode("nextNodePrinted");
        SimpleNode nodeWithNext = new SimpleNode("nodeWithNextPrinted");

        // Inject the mock into the private 'next' field of the node under test.
        Field nextField = Node.class.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(nodeWithNext, nextNode);

        // Verify that printNext() delegates to the next node's print().
        assertEquals("nextNodePrinted", nodeWithNext.printNext());

        // -----------------------------------------------------------------
        // Scenario 2: the node's next reference is null.
        // -----------------------------------------------------------------
        SimpleNode nodeWithoutNext = new SimpleNode("nodeWithoutNextPrinted");
        // Ensure the 'next' field is null.
        nextField.set(nodeWithoutNext, null);

        // According to the implementation, a null next should yield the
        // literal string "null".
        assertEquals("null", nodeWithoutNext.printNext());
    }
}
