package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Node;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Test for {@link Node#setNext(Node)}.
 */
public class Node_setNext_5_STest {

    // Minimal concrete implementation of the abstract Node class.
    private static class DummyNode extends Node {
        @Override
        public void evaluate(StringBuilder sb, Map<String, String> properties) {
            // No‑op for testing purposes.
        }
    }

    @Test
    public void testSetNext() throws Exception {
        // Arrange: create two distinct nodes.
        Node first = new DummyNode();
        Node second = new DummyNode();

        // Act: set the next node.
        first.setNext(second);

        // Assert: the private 'next' field now references the second node.
        Field nextField = Node.class.getDeclaredField("next");
        nextField.setAccessible(true);
        assertSame("The next node should be the one that was set", second, nextField.get(first));

        // Act: set the next node to null.
        first.setNext(null);

        // Assert: the 'next' field should now be null.
        assertNull("The next node should be null after setting null", nextField.get(first));
    }
}
