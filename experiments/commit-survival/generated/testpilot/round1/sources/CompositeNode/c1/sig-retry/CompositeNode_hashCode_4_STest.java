package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link CompositeNode#hashCode()}.
 *
 * The test verifies three aspects:
 * <ul>
 *   <li>hashCode is consistent for the same instance.</li>
 *   <li>Two distinct {@code CompositeNode} objects that contain the same children
 *       produce the same hash code.</li>
 *   <li>Changing the internal state (adding an extra child) changes the hash code.</li>
 * </ul>
 */
public class CompositeNode_hashCode_4_STest {

    /**
     * Helper that injects a child into a {@link CompositeNode} using reflection.
     * This is necessary because the public API of {@code CompositeNode} does not
     * expose a method for adding children in the version of Logback used for the
     * kata.
     */
    @SuppressWarnings("unchecked")
    private static void addChildViaReflection(CompositeNode node, Node child) {
        try {
            // The 'children' list is declared in the superclass {@link Node}.
            Field childrenField = Node.class.getDeclaredField("children");
            childrenField.setAccessible(true);
            List<Node> children = (List<Node>) childrenField.get(node);
            children.add(child);
        } catch (Exception e) {
            throw new RuntimeException("Failed to inject child via reflection", e);
        }
    }

    @Test
    public void testHashCode() {
        // CompositeNode requires a name in its constructor.
        CompositeNode nodeA = new CompositeNode("nodeA");
        CompositeNode nodeB = new CompositeNode("nodeB");

        // Consistency: repeated calls must return the same value.
        int firstHash = nodeA.hashCode();
        assertEquals("hashCode should be consistent across invocations",
                firstHash, nodeA.hashCode());

        // Prepare a mock child node – the concrete type of the child is irrelevant for hashCode.
        Node mockChild = Mockito.mock(Node.class);

        // Add the same mock child to both nodes via reflection.
        addChildViaReflection(nodeA, mockChild);
        addChildViaReflection(nodeB, mockChild);

        // Equality of hash codes for logically equal structures.
        assertEquals(
                "Two CompositeNode objects with identical children must have equal hashCodes",
                nodeA.hashCode(),
                nodeB.hashCode()
        );

        // Modify nodeB by adding an additional child.
        Node anotherMockChild = Mockito.mock(Node.class);
        addChildViaReflection(nodeB, anotherMockChild);

        // The hash code must now differ because the internal state changed.
        assertNotEquals(
                "Hash code must change when the node's children change",
                nodeA.hashCode(),
                nodeB.hashCode()
        );
    }
}
