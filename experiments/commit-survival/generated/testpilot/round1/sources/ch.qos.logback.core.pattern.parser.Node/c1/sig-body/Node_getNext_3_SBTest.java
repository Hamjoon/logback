package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Node#getNext()}.
 */
public class Node_getNext_3_SBTest {

    @Test
    public void testGetNext() throws Exception {
        // Create two distinct nodes
        Node first = new Node(0, "first");
        Node second = new Node(1, "second");

        // Verify that a newly created node has no next node
        assertNull("A fresh node should have a null next reference", first.getNext());

        // Use reflection to set the private 'next' field of the first node
        Field nextField = Node.class.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(first, second);

        // The getter should now return the node we linked
        assertSame("getNext() should return the node that was set as next", second, first.getNext());

        // Also verify that the second node's next is still null (no side‑effects)
        assertNull("The second node should still have a null next reference", second.getNext());
    }
}
