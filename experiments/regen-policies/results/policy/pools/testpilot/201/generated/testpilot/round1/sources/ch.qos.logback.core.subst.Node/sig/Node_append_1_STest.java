package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Node;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Node#append(Node)}.
 */
public class Node_append_1_STest {

    @Test
    public void testAppend() {
        // Create a root node and three child nodes.
        Node root = new Node();
        Node child1 = new Node();
        Node child2 = new Node();
        Node child3 = new Node();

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

        // Verify that the chain length is exactly three.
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
