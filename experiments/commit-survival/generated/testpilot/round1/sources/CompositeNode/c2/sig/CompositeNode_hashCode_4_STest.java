package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link CompositeNode#hashCode()}.
 */
public class CompositeNode_hashCode_4_STest {

    @Test
    public void testHashCode() {
        // Create two CompositeNode instances
        CompositeNode nodeA = new CompositeNode();
        CompositeNode nodeB = new CompositeNode();

        // Create a mock child node (the concrete type of Node is not important for hashCode)
        Node child = Mockito.mock(Node.class);

        // Add the same child to both CompositeNode instances
        nodeA.addChild(child);
        nodeB.addChild(child);

        // The hash codes must be equal because the internal state (children list) is identical
        assertEquals("Hash codes should be equal for identical CompositeNode structures",
                nodeA.hashCode(), nodeB.hashCode());

        // Modify one of the nodes by adding an additional child
        Node anotherChild = Mockito.mock(Node.class);
        nodeA.addChild(anotherChild);

        // Now the hash codes must differ
        assertNotEquals("Hash codes should differ after structural change",
                nodeA.hashCode(), nodeB.hashCode());
    }
}
