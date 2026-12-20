package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Test for {@link Node#dump()}.
 */
public class Node_dump_3_SBTest {

    /**
     * Simple concrete Node implementation for testing.
     */
    private static class TestNode extends Node {
        private final String name;

        TestNode(String name) {
            this.name = name;
        }

        TestNode(String name, Node next) {
            this.name = name;
            this.next = next; // 'next' is protected in Node
        }

        @Override
        public String toString() {
            return name;
        }
    }

    @Test
    public void testDump() {
        // Build a chain: A -> B -> null
        TestNode nodeB = new TestNode("B");
        TestNode nodeA = new TestNode("A", nodeB);

        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            nodeA.dump();
        } finally {
            // Restore original System.out
            System.setOut(originalOut);
        }

        String output = baos.toString();
        // Expected: "A -> B ->  null"
        assertEquals("A -> B ->  null", output);
    }
}
