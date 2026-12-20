package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link Node#append(Node)}.
 */
public class Node_append_1_STest {

    @Test
    public void testAppend() {
        // Create a root node and three child nodes.
        // The {@link Node} class requires a {@link Node.Type} and a value.
        Node root   = new Node(Node.Type.LITERAL, "root");
        Node child1 = new Node(Node.Type.LITERAL, "c1");
        Node child2 = new Node(Node.Type.LITERAL, "c2");
        Node child3 = new Node(Node.Type.LITERAL, "c3");

        // Append the first child and verify the link.
        root.append(child1);
        assertSame("first append should set root.next", child1, root.next);
        assertNull("newly appended node should have no next", child1.next);

        // Append a second child and verify the chain order.
        root.append(child2);
        assertSame("second append should be reachable via root.next.next", child2, root.next.next);
        assertNull("second appended node should have no next", child2.next);

        // Append a third child and verify the full chain.
        root.append(child3);
        assertSame("third append should be reachable via root.next.next.next", child3, root.next.next.next);
        assertNull("third appended node should have no next", child3.next);

        // Verify that the chain length is exactly three children + the root.
        int count = 0;
        for (Node n = root; n != null; n = n.next) {
            count++;
        }
        assertEquals("chain should contain exactly four nodes (root + 3 children)", 4, count);

        // Appending null must be a no‑op and must not throw.
        root.append(null);
        // The chain should remain unchanged.
        assertSame(child1, root.next);
        assertSame(child2, root.next.next);
        assertSame(child3, root.next.next.next);
        assertNull(root.next.next.next.next);
    }
}
