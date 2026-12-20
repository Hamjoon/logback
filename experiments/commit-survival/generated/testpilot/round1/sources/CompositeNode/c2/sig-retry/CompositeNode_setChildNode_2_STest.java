package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link CompositeNode#setChildNode(Node)}.
 * The original test failed because {@link CompositeNode} does not have a no‑arg
 * constructor – it requires a {@code String} argument (the node name).  The test
 * now supplies a dummy name and verifies that the child node is stored and
 * retrievable.
 */
public class CompositeNode_setChildNode_2_STest {

    @Test
    public void testSetChildNode() {
        // Arrange: create a CompositeNode with a dummy name and a mock child Node
        CompositeNode compositeNode = new CompositeNode("dummyNode");
        Node mockChild = Mockito.mock(Node.class);

        // Act: set the child node
        compositeNode.setChildNode(mockChild);

        // Assert: the child node should be stored and retrievable
        assertSame(
            "The child node should be the same instance that was set",
            mockChild,
            compositeNode.getChildNode()
        );
    }
}
