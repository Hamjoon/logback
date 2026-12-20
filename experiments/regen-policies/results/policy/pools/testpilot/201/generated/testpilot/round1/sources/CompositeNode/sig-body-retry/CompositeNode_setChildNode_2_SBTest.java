package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.CompositeNode;
import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.assertSame;
import org.mockito.Mockito;

/**
 * Tests for {@link CompositeNode#setChildNode(Node)}.
 */
public class CompositeNode_setChildNode_2_SBTest {

    @Test
    public void testSetChildNode() {
        // Arrange: create a CompositeNode (requires a name) and a mock child Node
        CompositeNode compositeNode = new CompositeNode("testNode");
        Node mockChild = Mockito.mock(Node.class);

        // Act: set the child node
        compositeNode.setChildNode(mockChild);

        // Assert: the child node is stored correctly
        assertSame("The child node should be the same instance that was set",
                mockChild, compositeNode.getChildNode());

        // Additional check: setting a null child should clear the reference
        compositeNode.setChildNode(null);
        assertSame("Setting null should clear the child node reference",
                null, compositeNode.getChildNode());
    }
}
