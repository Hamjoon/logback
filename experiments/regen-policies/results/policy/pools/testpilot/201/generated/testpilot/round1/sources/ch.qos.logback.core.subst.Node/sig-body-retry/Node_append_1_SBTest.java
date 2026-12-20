package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_append_1_SBTest {

    /**
     * Simple concrete implementation of the abstract {@link Node} class.
     * It uses a literal type with an empty string value – the actual
     * content is irrelevant for the append‑behaviour test.
     */
    private static class TestNode extends Node {
        TestNode() {
            super(Node.Type.LITERAL, "");
        }
    }

    @Test
    public void testAppend() {
        // Create a root node (concrete subclass)
        Node root = new TestNode();

        // Initially, the next reference should be null
        assertNull("Root.next should be null before any append", root.next);

        // Append a first node and verify the link
        Node first = new TestNode();
        root.append(first);
        assertSame("Root.next should point to the first appended node", first, root.next);
        assertNull("First.next should be null after being appended as the only node", first.next);

        // Append a second node and verify the chain
        Node second = new TestNode();
        root.append(second);
        // The root's next should still be the first node
        assertSame("Root.next should still be the first node after second append", first, root.next);
        // The first node's next should now point to the second node
        assertSame("First.next should point to the second node", second, first.next);
        assertNull("Second.next should be null as it is the tail", second.next);

        // Append a third node to further confirm the loop works
        Node third = new TestNode();
        root.append(third);
        assertSame("Second.next should point to the third node", third, second.next);
        assertNull("Third.next should be null as it becomes the new tail", third.next);

        // Append a null node – the list should remain unchanged
        root.append(null);
        // Verify the existing chain is intact
        assertSame("Root.next should still be the first node after null append", first, root.next);
        assertSame("First.next should still be the second node after null append", second, first.next);
        assertSame("Second.next should still be the third node after null append", third, second.next);
        assertNull("Third.next should still be null after null append", third.next);
    }
}
