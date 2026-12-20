package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Node;
import org.junit.Test;
import static org.junit.Assert.*;

public class Node_append_1_SBTest {

    @Test
    public void testAppend() {
        // Create a root node (anonymous concrete subclass)
        Node root = new Node() {};

        // Initially, the next reference should be null
        assertNull("Root.next should be null before any append", root.next);

        // Append a first node and verify the link
        Node first = new Node() {};
        root.append(first);
        assertSame("Root.next should point to the first appended node", first, root.next);
        assertNull("First.next should be null after being appended as the only node", first.next);

        // Append a second node and verify the chain
        Node second = new Node() {};
        root.append(second);
        // The root's next should still be the first node
        assertSame("Root.next should still be the first node after second append", first, root.next);
        // The first node's next should now point to the second node
        assertSame("First.next should point to the second node", second, first.next);
        assertNull("Second.next should be null as it is the tail", second.next);

        // Append a third node to further confirm the loop works
        Node third = new Node() {};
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
