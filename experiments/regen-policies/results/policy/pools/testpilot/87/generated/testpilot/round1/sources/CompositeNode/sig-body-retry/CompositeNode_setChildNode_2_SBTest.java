package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link CompositeNode#setChildNode(Node)}.
 * The original test failed because {@link CompositeNode} does not have a no‑arg
 * constructor; it requires a {@code String} argument (the node's name).  The test
 * now supplies a dummy name and also imports the {@code Node} type explicitly.
 */
public class CompositeNode_setChildNode_2_SBTest {

    @Test
    public void testSetChildNode() {
        // Arrange: create a CompositeNode with a dummy name and a mock child Node
        CompositeNode composite = new CompositeNode("dummyName");
        Node mockChild = Mockito.mock(Node.class);

        // Act: set the child node
        composite.setChildNode(mockChild);

        // Assert: the child node should be the same instance we set
        assertSame("The child node should be the one that was set", mockChild, composite.getChildNode());

        // Act: set the child node to null
        composite.setChildNode(null);

        // Assert: the child node should now be null
        assertNull("The child node should be null after setting null", composite.getChildNode());
    }
}
