package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Node;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link Node#setNext(Node)}.
 */
public class Node_setNext_5_SBTest {

    @Test
    public void testSetNext() throws Exception {
        // Create a real Node instance using a CALLS_REAL_METHODS mock.
        // This gives us a concrete object where the concrete method setNext
        // will be executed while the abstract evaluate method is mocked.
        Node node = Mockito.mock(Node.class, Mockito.CALLS_REAL_METHODS);
        Node nextNode = Mockito.mock(Node.class, Mockito.CALLS_REAL_METHODS);
        Node anotherNode = Mockito.mock(Node.class, Mockito.CALLS_REAL_METHODS);

        // Access the private 'next' field via reflection.
        Field nextField = Node.class.getDeclaredField("next");
        nextField.setAccessible(true);

        // Initially the 'next' field should be null.
        assertNull("Initial next field must be null", nextField.get(node));

        // Set a non‑null next node and verify.
        node.setNext(nextNode);
        assertSame("next field should reference the node passed to setNext",
                nextNode, nextField.get(node));

        // Overwrite the next node with a different instance.
        node.setNext(anotherNode);
        assertSame("next field should be updated to the new node",
                anotherNode, nextField.get(node));

        // Setting the next node to null should clear the reference.
        node.setNext(null);
        assertNull("next field should be null after setting null", nextField.get(node));
    }
}
