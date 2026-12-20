package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Node#recursive(Node, StringBuilder)}.
 */
public class Node_recursive_4_SBTest {

    @Test
    public void testRecursive() {
        // Create three mock Node instances and stub their toString() values.
        Node n1 = Mockito.mock(Node.class);
        Node n2 = Mockito.mock(Node.class);
        Node n3 = Mockito.mock(Node.class);

        Mockito.when(n1.toString()).thenReturn("A");
        Mockito.when(n2.toString()).thenReturn("B");
        Mockito.when(n3.toString()).thenReturn("C");

        // Link the nodes via the package‑private 'next' field using reflection.
        try {
            java.lang.reflect.Field nextField = Node.class.getDeclaredField("next");
            nextField.setAccessible(true);
            nextField.set(n1, n2);
            nextField.set(n2, n3);
            nextField.set(n3, null);
        } catch (Exception e) {
            fail("Unable to set up node chain via reflection: " + e);
        }

        // Execute the method under test.
        StringBuilder sb = new StringBuilder();
        Node.recursive(n1, sb);

        // Verify the produced string matches the expected traversal.
        assertEquals("A --> B --> C --> null ", sb.toString());
    }
}
