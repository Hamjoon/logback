package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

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

    @Test
    public void testHashCode() {
        // Create two empty CompositeNode instances.
        CompositeNode nodeA = new CompositeNode();
        CompositeNode nodeB = new CompositeNode();

        // Consistency: repeated calls must return the same value.
        int firstHash = nodeA.hashCode();
        assertEquals("hashCode should be consistent across invocations", firstHash, nodeA.hashCode());

        // Prepare a mock child node – the concrete type of the child is irrelevant for hashCode.
        Node mockChild = Mockito.mock(Node.class);

        // Add the same mock child to both nodes.
        nodeA.addChild(mockChild);
        nodeB.addChild(mockChild);

        // Equality of hash codes for logically equal structures.
        assertEquals("Two CompositeNode objects with identical children must have equal hashCodes",
                nodeA.hashCode(), nodeB.hashCode());

        // Modify nodeB by adding an additional child.
        Node anotherMockChild = Mockito.mock(Node.class);
        nodeB.addChild(anotherMockChild);

        // The hash code must now differ because the internal state changed.
        assertNotEquals("Hash code must change when the node's children change",
                nodeA.hashCode(), nodeB.hashCode());
    }
}
