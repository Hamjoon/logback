package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Node;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Node#recursive(Node, StringBuilder)}.
 */
public class Node_recursive_4_SBTest {

    @Test
    public void testRecursive() throws Exception {
        // Create three mock nodes with predictable toString() values.
        Node n1 = Mockito.mock(Node.class);
        Node n2 = Mockito.mock(Node.class);
        Node n3 = Mockito.mock(Node.class);

        Mockito.when(n1.toString()).thenReturn("A");
        Mockito.when(n2.toString()).thenReturn("B");
        Mockito.when(n3.toString()).thenReturn("C");

        // Link the nodes: n1 -> n2 -> n3 -> null
        // The 'next' field is package‑private in the original source, so we set it via reflection
        // to avoid visibility issues with the mock objects.
        java.lang.reflect.Field nextField = Node.class.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(n1, n2);
        nextField.set(n2, n3);
        nextField.set(n3, null);

        // Use a real Node instance (or a spy) to invoke the actual recursive method.
        Node caller = new Node(); // the method is instance‑based, not static

        // 1. Normal chain
        StringBuilder sb = new StringBuilder();
        caller.recursive(n1, sb);
        assertEquals("A --> B --> C --> null ", sb.toString());

        // 2. Null start node should just produce "null "
        StringBuilder sbNull = new StringBuilder();
        caller.recursive(null, sbNull);
        assertEquals("null ", sbNull.toString());
    }
}
