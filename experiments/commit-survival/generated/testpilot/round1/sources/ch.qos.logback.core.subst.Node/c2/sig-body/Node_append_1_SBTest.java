package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Node#append(Node)}.
 */
public class Node_append_1_SBTest {

    @Test
    public void testAppend() {
        // Create real‑method mocks so that the actual append logic is executed
        Node root = Mockito.mock(Node.class, Mockito.CALLS_REAL_METHODS);
        Node first = Mockito.mock(Node.class, Mockito.CALLS_REAL_METHODS);
        Node second = Mockito.mock(Node.class, Mockito.CALLS_REAL_METHODS);

        // Initially the chain is empty
        assertNull("root.next should be null before any append", root.next);

        // Append the first node and verify the link
        root.append(first);
        assertSame("root.next should point to the first appended node", first, root.next);
        assertNull("first.next should still be null after first append", first.next);

        // Append a second node and verify the chain is extended correctly
        root.append(second);
        assertSame("first.next should point to the second appended node", second, first.next);
        assertNull("second.next should be null after being the tail", second.next);

        // Appending null must be a no‑op and must not disturb the existing chain
        root.append(null);
        assertSame("root.next must still be the first node after null append", first, root.next);
        assertSame("first.next must still be the second node after null append", second, first.next);
        assertNull("second.next must remain null after null append", second.next);
    }
}
