package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link Node#recursive(Node, StringBuilder)}.
 */
public class Node_recursive_4_SBTest {

    /**
     * Simple concrete subclass of {@link Node} that returns a predefined
     * string from {@code toString()}.  This allows us to control the output
     * without relying on reflection or Mockito.
     */
    private static class TestNode extends Node {
        private final String name;

        TestNode(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    @Test
    public void testRecursive() {
        // Create three concrete Node instances with predictable toString() values.
        TestNode n1 = new TestNode("A");
        TestNode n2 = new TestNode("B");
        TestNode n3 = new TestNode("C");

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
        // 'recursive' is an instance method, so invoke it on any node in the chain.
        n1.recursive(n1, sb);

        // Verify the produced string matches the expected traversal.
        assertEquals("A --> B --> C --> null ", sb.toString());
    }
}
