package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link Node#printNext()}.
 */
public class Node_printNext_7_SBTest {

    @Test
    public void testPrintNext() throws Exception {
        // Create a real‑method mock of the abstract Node class.
        Node node = Mockito.mock(Node.class, Mockito.CALLS_REAL_METHODS);
        Node nextNode = Mockito.mock(Node.class, Mockito.CALLS_REAL_METHODS);

        // Stub the toString() of the next node so we can verify the exact output.
        Mockito.when(nextNode.toString()).thenReturn("NEXT");

        // -----------------------------------------------------------------
        // 1) When the 'next' field is null the method must return an empty string.
        // -----------------------------------------------------------------
        setNextField(node, null);
        assertEquals("When next is null, printNext() should return empty string",
                     "", node.printNext());

        // -----------------------------------------------------------------
        // 2) When the 'next' field is non‑null the method must return
        //    \" -> \" followed by the next node's toString().
        // -----------------------------------------------------------------
        setNextField(node, nextNode);
        assertEquals("When next is set, printNext() should prepend \" -> \"",
                     " -> NEXT", node.printNext());
    }

    /**
     * Helper that uses reflection to set the protected {@code next} field of a {@link Node}
     * instance. This works for both real instances and Mockito mocks.
     */
    private static void setNextField(Node target, Node value) throws Exception {
        Field nextField = Node.class.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(target, value);
    }
}
