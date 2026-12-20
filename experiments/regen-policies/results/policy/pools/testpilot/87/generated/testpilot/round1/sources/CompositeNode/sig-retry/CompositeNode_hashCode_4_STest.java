package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Method;

/**
 * Tests for {@link CompositeNode#hashCode()}.
 */
public class CompositeNode_hashCode_4_STest {

    /**
     * Helper that invokes the (possibly non‑public) {@code addChild(Node)} method
     * of {@link CompositeNode} via reflection.
     */
    private static void addChildReflectively(CompositeNode node, Node child) {
        try {
            Method addChild = CompositeNode.class.getDeclaredMethod("addChild", Node.class);
            addChild.setAccessible(true);
            addChild.invoke(node, child);
        } catch (Exception e) {
            throw new RuntimeException("Unable to add child reflectively", e);
        }
    }

    @Test
    public void testHashCode() {
        // CompositeNode requires a name (String) in its constructor.
        CompositeNode node1 = new CompositeNode("node1");
        CompositeNode node2 = new CompositeNode("node2");

        // hashCode must be consistent for the same instance.
        int firstHash = node1.hashCode();
        assertEquals(firstHash, node1.hashCode());

        // Two empty CompositeNode objects should produce the same hash code.
        assertEquals(node1.hashCode(), node2.hashCode());

        // Create a mock child node with a deterministic hashCode.
        Node child = Mockito.mock(Node.class);
        Mockito.when(child.hashCode()).thenReturn(12345);

        // Add the same child to both CompositeNode instances via reflection.
        addChildReflectively(node1, child);
        addChildReflectively(node2, child);

        // After adding identical children, hash codes must still match.
        assertEquals(node1.hashCode(), node2.hashCode());

        // Add a different child to node1 only.
        Node anotherChild = Mockito.mock(Node.class);
        Mockito.when(anotherChild.hashCode()).thenReturn(67890);
        addChildReflectively(node1, anotherChild);

        // The hash codes must now differ because the internal state differs.
        assertNotEquals(node1.hashCode(), node2.hashCode());
    }
}
