package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Node#setNext(Node)}.
 */
public class Node_setNext_5_SBTest {

    /**
     * Verifies that {@code setNext} correctly assigns the {@code next}
     * field, including the ability to set it to {@code null}.
     */
    @Test
    public void testSetNext() throws Exception {
        // Create two concrete Node instances via anonymous subclasses.
        // The Node constructors require a {@link Node.Type} and at least one
        // additional argument (the value associated with the node).  For the
        // purpose of this test we can safely pass {@code null} for those
        // arguments because they are not used by {@code setNext}.
        Node nodeA = new Node(Node.Type.LITERAL, null) {
            @Override
            public void evaluate(StringBuilder sbuf, PropertyContainer container) {
                // no‑op for testing
            }
        };
        Node nodeB = new Node(Node.Type.LITERAL, null) {
            @Override
            public void evaluate(StringBuilder sbuf, PropertyContainer container) {
                // no‑op for testing
            }
        };

        // Initially the 'next' field should be null.
        Field nextField = Node.class.getDeclaredField("next");
        nextField.setAccessible(true);
        assertNull("Initial next should be null", nextField.get(nodeA));

        // Set next to nodeB and verify.
        nodeA.setNext(nodeB);
        assertSame("next should reference nodeB after setNext", nodeB, nextField.get(nodeA));

        // Set next back to null and verify.
        nodeA.setNext(null);
        assertNull("next should be null after setting null", nextField.get(nodeA));
    }
}
