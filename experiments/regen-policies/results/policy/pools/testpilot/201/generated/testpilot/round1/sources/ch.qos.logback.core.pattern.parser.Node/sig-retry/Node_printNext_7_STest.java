package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Node#printNext()}.
 */
public class Node_printNext_7_STest {

    /**
     * Verifies that {@code printNext()} returns an empty string when the
     * {@code next} reference is {@code null} and returns the {@code toString()}
     * representation of the next node otherwise.
     */
    @Test
    public void testPrintNext() throws Exception {
        // ----- scenario 1 : next == null -----
        TestNode nodeWithoutNext = new TestNode("first");
        // (no next is set – the default value is null)
        assertEquals("When next is null, printNext() should return an empty string",
                     "", nodeWithoutNext.printNext());

        // ----- scenario 2 : next != null -----
        TestNode first = new TestNode("first");
        TestNode second = new TestNode("second");

        // Use reflection to inject the 'next' node because the field is package‑private.
        Field nextField = Node.class.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(first, second);

        // The method should delegate to the next node's toString().
        assertEquals("When next is set, printNext() should return next.toString()",
                     "second", first.printNext());
    }

    /**
     * Minimal concrete implementation of {@link Node} required for the test.
     * Only {@code accept} and {@code toString} are implemented; all other
     * behaviour is inherited from the real {@code Node} class.
     */
    private static class TestNode extends Node {
        private final String label;

        TestNode(String label) {
            // The concrete type value is irrelevant for this test; use 0.
            super(0);
            this.label = label;
        }

        @Override
        public void accept(NodeVisitor visitor) {
            // No‑op for testing purposes.
        }

        @Override
        public String toString() {
            return label;
        }
    }
}
