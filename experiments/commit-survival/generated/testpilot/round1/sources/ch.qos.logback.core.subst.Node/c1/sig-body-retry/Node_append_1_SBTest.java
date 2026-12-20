package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Node;
import ch.qos.logback.core.subst.Node.Type;
import org.junit.Test;
import static org.junit.Assert.*;

public class Node_append_1_SBTest {

    @Test
    public void testAppend() {
        // Create a root node and two child nodes using the public constructors
        Node root   = new Node(Type.LITERAL, "root");
        Node child1 = new Node(Type.LITERAL, "child1");
        Node child2 = new Node(Type.LITERAL, "child2");

        // Append first child and verify linkage
        root.append(child1);
        assertSame("First appended node should become root.next", child1, root.next);
        assertNull("child1.next should be null after first append", child1.next);

        // Append a null node – list should remain unchanged
        root.append(null);
        assertSame("Appending null must not modify root.next", child1, root.next);
        assertNull("Appending null must not modify child1.next", child1.next);

        // Append second child and verify it is added at the end of the chain
        root.append(child2);
        assertSame("root.next should still be the first child", child1, root.next);
        assertSame("Second appended node should become child1.next", child2, child1.next);
        assertNull("child2.next should be null after being appended at the end", child2.next);
    }
}
