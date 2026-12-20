package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Node;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

public class Node_recursive_4_SBTest {

    @Test
    public void testRecursive() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify behaviour when the supplied node is null.
        // -----------------------------------------------------------------
        StringBuilder sbNull = new StringBuilder();

        // Node.recursive is an instance method, so we need an instance to invoke it.
        Node helper = new Node();
        helper.recursive(null, sbNull);
        assertEquals("null ", sbNull.toString());

        // -----------------------------------------------------------------
        // 2. Verify traversal of a three‑node linked list.
        // -----------------------------------------------------------------
        // Create mock Node instances.
        Node n1 = Mockito.mock(Node.class);
        Node n2 = Mockito.mock(Node.class);
        Node n3 = Mockito.mock(Node.class);

        // Stub toString() for each node.
        Mockito.when(n1.toString()).thenReturn("A");
        Mockito.when(n2.toString()).thenReturn("B");
        Mockito.when(n3.toString()).thenReturn("C");

        // Use reflection to set the package‑private 'next' field.
        Field nextField = Node.class.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(n1, n2);
        nextField.set(n2, n3);
        nextField.set(n3, null);

        // Execute the method under test.
        StringBuilder sb = new StringBuilder();
        helper.recursive(n1, sb);

        // Expected format: "A --> B --> C --> null "
        assertEquals("A --> B --> C --> null ", sb.toString());
    }
}
