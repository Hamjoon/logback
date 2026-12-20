package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link Node#printNext()}.
 */
public class Node_printNext_7_STest {

    @Test
    public void testPrintNext() throws Exception {
        // -----------------------------------------------------------------
        // Scenario 1: the node has a non‑null next node.
        // -----------------------------------------------------------------
        // Create a real Node instance (with real method implementations) but
        // mock all other behaviour.
        Node nodeWithNext = Mockito.mock(Node.class, Mockito.CALLS_REAL_METHODS);

        // Create a mock for the next node and stub its print() method.
        Node nextNode = Mockito.mock(Node.class);
        Mockito.when(nextNode.print()).thenReturn("nextNodePrinted");

        // Inject the mock into the private 'next' field of the node under test.
        Field nextField = Node.class.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(nodeWithNext, nextNode);

        // Verify that printNext() delegates to the next node's print().
        assertEquals("nextNodePrinted", nodeWithNext.printNext());

        // -----------------------------------------------------------------
        // Scenario 2: the node's next reference is null.
        // -----------------------------------------------------------------
        Node nodeWithoutNext = Mockito.mock(Node.class, Mockito.CALLS_REAL_METHODS);
        // Ensure the 'next' field is null (it is by default, but we set it
        // explicitly for clarity).
        nextField.set(nodeWithoutNext, null);

        // According to the implementation, a null next should yield the
        // literal string "null".
        assertEquals("null", nodeWithoutNext.printNext());
    }
}
