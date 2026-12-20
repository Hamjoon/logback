package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CompositeNode#hashCode()}.
 */
public class CompositeNode_hashCode_4_STest {

    @Test
    public void testHashCode() {
        // Create two empty CompositeNode instances.
        CompositeNode node1 = new CompositeNode();
        CompositeNode node2 = new CompositeNode();

        // hashCode must be consistent for the same instance.
        int firstHash = node1.hashCode();
        assertEquals(firstHash, node1.hashCode());

        // Two empty CompositeNode objects should produce the same hash code.
        assertEquals(node1.hashCode(), node2.hashCode());

        // Create a mock child node with a deterministic hashCode.
        Node child = Mockito.mock(Node.class);
        Mockito.when(child.hashCode()).thenReturn(12345);

        // Add the same child to both CompositeNode instances.
        node1.addChild(child);
        node2.addChild(child);

        // After adding identical children, hash codes must still match.
        assertEquals(node1.hashCode(), node2.hashCode());

        // Add a different child to node1 only.
        Node anotherChild = Mockito.mock(Node.class);
        Mockito.when(anotherChild.hashCode()).thenReturn(67890);
        node1.addChild(anotherChild);

        // The hash codes must now differ because the internal state differs.
        assertNotEquals(node1.hashCode(), node2.hashCode());
    }
}
