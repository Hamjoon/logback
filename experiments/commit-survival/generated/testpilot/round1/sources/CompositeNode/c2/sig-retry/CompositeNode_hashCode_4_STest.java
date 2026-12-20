package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link CompositeNode#hashCode()}.
 */
public class CompositeNode_hashCode_4_STest {

    /**
     * A thin concrete subclass that exposes the protected {@code addChild} method
     * of {@link CompositeNode}.  The constructor of {@code CompositeNode} requires
     * a {@code String} argument (the node name), so we simply forward it.
     */
    private static class TestCompositeNode extends CompositeNode {
        TestCompositeNode(String name) {
            super(name);
        }

        /** Expose the protected {@code addChild} method for the test. */
        void add(Node child) {
            super.addChild(child);
        }
    }

    @Test
    public void testHashCode() {
        // Create two CompositeNode instances with distinct names
        CompositeNode nodeA = new TestCompositeNode("nodeA");
        CompositeNode nodeB = new TestCompositeNode("nodeB");

        // Create a mock child node (the concrete type of Node is not important for hashCode)
        Node child = Mockito.mock(Node.class);

        // Add the same child to both CompositeNode instances
        ((TestCompositeNode) nodeA).add(child);
        ((TestCompositeNode) nodeB).add(child);

        // The hash codes must be equal because the internal state (children list) is identical
        assertEquals(
                "Hash codes should be equal for identical CompositeNode structures",
                nodeA.hashCode(),
                nodeB.hashCode()
        );

        // Modify one of the nodes by adding an additional child
        Node anotherChild = Mockito.mock(Node.class);
        ((TestCompositeNode) nodeA).add(anotherChild);

        // Now the hash codes must differ
        assertNotEquals(
                "Hash codes should differ after structural change",
                nodeA.hashCode(),
                nodeB.hashCode()
        );
    }
}
