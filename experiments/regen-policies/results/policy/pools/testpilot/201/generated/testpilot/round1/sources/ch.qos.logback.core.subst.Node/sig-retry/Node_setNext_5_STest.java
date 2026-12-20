package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Node_setNext_5_STest {

    /**
     * Utility that uses reflection to read the {@code next} field of a {@link Node}
     * instance. The field is package‑private in the Logback source, so it cannot be
     * accessed directly from the test code.
     */
    private static Node getNextReflectively(Node node) throws Exception {
        Field nextField = Node.class.getDeclaredField("next");
        nextField.setAccessible(true);
        return (Node) nextField.get(node);
    }

    @Test
    public void testSetNext() throws Exception {
        // Create a concrete Node instance via an anonymous subclass.
        // The real Node class does not have a no‑arg constructor; it requires a
        // Type and a value.  For the purpose of this test we can use any type
        // (e.g., LITERAL) and a null value.
        Node first = new Node(Node.Type.LITERAL, null) {
            @Override
            public void evaluate(StringBuilder sb, PropertyContainer container) {
                // no‑op for testing
            }
        };

        Node second = new Node(Node.Type.LITERAL, null) {
            @Override
            public void evaluate(StringBuilder sb, PropertyContainer container) {
                // no‑op for testing
            }
        };

        // Initially, the next reference should be null.
        assertNull("Initially the next node must be null", getNextReflectively(first));

        // Set the next node and verify the linkage.
        first.setNext(second);
        assertSame("setNext should link the provided node", second, getNextReflectively(first));

        // Setting next to null should clear the link.
        first.setNext(null);
        assertNull("setNext(null) should clear the next reference", getNextReflectively(first));
    }
}
