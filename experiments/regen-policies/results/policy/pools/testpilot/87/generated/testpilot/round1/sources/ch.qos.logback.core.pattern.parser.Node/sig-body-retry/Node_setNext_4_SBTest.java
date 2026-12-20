package ch.qos.logback.core.pattern.parser;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

/**
 * Test that {@link Node#setNext(Node)} correctly assigns the next node.
 *
 * The original test used {@code LiteralNode}, which is not available in the
 * compilation unit for this kata.  To keep the test self‑contained we define a
 * minimal concrete {@code Node} implementation ( {@code SimpleNode} ) inside the
 * test class and use it instead.
 */
public class Node_setNext_4_SBTest {

    /** Minimal concrete subclass of {@link Node} used only for testing. */
    private static class SimpleNode extends Node {
        /** Creates a node with an arbitrary type value. */
        SimpleNode() {
            // The actual type value is irrelevant for this test; 0 is a safe default.
            super(0);
        }
    }

    @Test
    public void testSetNext() throws Exception {
        // Arrange: create two concrete Node instances
        SimpleNode first = new SimpleNode();
        SimpleNode second = new SimpleNode();

        // Act: set the next node
        first.setNext(second);

        // Assert: the private 'next' field of the first node should reference the second node
        Field nextField = Node.class.getDeclaredField("next");
        nextField.setAccessible(true);
        Object actual = nextField.get(first);
        assertSame("setNext should correctly assign the next node", second, actual);
    }
}
