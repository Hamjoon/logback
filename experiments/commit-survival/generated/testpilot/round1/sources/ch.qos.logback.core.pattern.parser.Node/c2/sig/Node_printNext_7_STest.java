package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link Node#printNext()}.
 */
public class Node_printNext_7_STest {

    /**
     * Simple concrete {@link Node} implementation used only for testing.
     */
    private static class TestNode extends Node {
        private final String name;

        TestNode(String name) {
            this.name = name;
        }

        /** expose the protected {@code next} field for the test */
        void setNext(Node n) {
            this.next = n;
        }

        @Override
        public String getNodeName() {
            return name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    @Test
    public void testPrintNext() {
        // node without a successor should return the empty string
        TestNode solitary = new TestNode("solitary");
        assertEquals("When there is no next node, printNext() must return an empty string",
                "", solitary.printNext());

        // node with a successor should return the successor's string representation
        TestNode first = new TestNode("first");
        TestNode second = new TestNode("second");
        first.setNext(second);

        assertEquals("When a next node exists, printNext() must return its toString() value",
                "second", first.printNext());
    }
}
