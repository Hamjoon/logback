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

        /**
         * Calls the appropriate {@link Node} constructor.
         * The exact type value is irrelevant for this test, so we use {@code 0}.
         */
        TestNode(String name) {
            super(0);               // Node requires an int argument
            this.name = name;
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
        first.setNext(second);   // use the public method from Node

        assertEquals("When a next node exists, printNext() must return its toString() value",
                "second", first.printNext());
    }
}
