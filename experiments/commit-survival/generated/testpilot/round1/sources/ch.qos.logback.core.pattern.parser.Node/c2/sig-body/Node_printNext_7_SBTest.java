package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests the {@code printNext()} method of {@link Node}.
 */
public class Node_printNext_7_SBTest {

    @Test
    public void testPrintNext() throws Exception {
        // Create a mock of the abstract Node that calls real methods.
        Node node = Mockito.mock(Node.class, Mockito.CALLS_REAL_METHODS);

        // -----------------------------------------------------------------
        // 1. When the 'next' field is null the method must return an empty string.
        // -----------------------------------------------------------------
        Field nextField = Node.class.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(node, null);               // explicitly set to null
        assertEquals("Expected empty string when next is null",
                     "", node.printNext());

        // -----------------------------------------------------------------
        // 2. When the 'next' field is non‑null the method must return
        //    \" -> \" followed by the result of next.toString().
        // -----------------------------------------------------------------
        Node nextNode = Mockito.mock(Node.class, Mockito.CALLS_REAL_METHODS);
        // Stub the toString() of the next node so we have a predictable output.
        Mockito.when(nextNode.toString()).thenReturn("NEXT");

        // Inject the stubbed next node.
        nextField.set(node, nextNode);

        assertEquals("Expected formatted string when next is present",
                     " -> NEXT", node.printNext());
    }
}
