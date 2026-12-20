package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Node#printNext()}.
 */
public class Node_printNext_7_SBTest {

    @Test
    public void testPrintNext() throws Exception {
        // -----------------------------------------------------------------
        // 1. When the next node is null the method must return an empty string.
        // -----------------------------------------------------------------
        Node node = new Node(0) {
            @Override
            public int getType() {
                return 0;
            }

            @Override
            public void accept(Visitor visitor) {
                // no‑op
            }

            @Override
            public String toString() {
                return "RootNode";
            }
        };
        // By default the 'next' field is null.
        assertEquals("When next == null printNext() should return empty string",
                     "", node.printNext());

        // -----------------------------------------------------------------
        // 2. When the next node is non‑null the method must return
        //    \" -> \" followed by the next node's toString() value.
        // -----------------------------------------------------------------
        Node mockNext = Mockito.mock(Node.class);
        Mockito.when(mockNext.toString()).thenReturn("MockNextNode");

        // Try to set the next node via a public setter if it exists,
        // otherwise fall back to direct field access.
        try {
            Method setNext = Node.class.getDeclaredMethod("setNext", Node.class);
            setNext.setAccessible(true);
            setNext.invoke(node, mockNext);
        } catch (NoSuchMethodException e) {
            // No public setter – manipulate the private field directly.
            Field nextField = Node.class.getDeclaredField("next");
            nextField.setAccessible(true);
            nextField.set(node, mockNext);
        }

        assertEquals("When next != null printNext() should prepend \" -> \"",
                     " -> MockNextNode", node.printNext());
    }
}
