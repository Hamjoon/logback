package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Node#setNext(Node)}.
 */
public class Node_setNext_5_SBTest {

    @Test
    public void testSetNext() throws Exception {
        // Create two concrete Node instances using the protected constructors.
        // The concrete subclass does not need to add any behaviour – the
        // constructors initialise the required fields (type, value).
        Node first = new Node(Node.Type.LITERAL, "first") { };
        Node second = new Node(Node.Type.LITERAL, "second") { };

        // -----------------------------------------------------------------
        // 1. Normal case – set a non‑null next node
        // -----------------------------------------------------------------
        first.setNext(second);

        // Use reflection to read the private/protected 'next' field
        Field nextField = Node.class.getDeclaredField("next");
        nextField.setAccessible(true);
        Object nextValue = nextField.get(first);
        assertSame("The next node should be the one that was set", second, nextValue);

        // -----------------------------------------------------------------
        // 2. Edge case – set null as the next node
        // -----------------------------------------------------------------
        first.setNext(null);
        Object clearedValue = nextField.get(first);
        assertNull("Setting null should clear the next reference", clearedValue);
    }
}
