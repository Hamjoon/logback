package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.CompositeNode;
import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CompositeNode#getChildNode()}.
 */
public class CompositeNode_getChildNode_1_SBTest {

    @Test
    public void testGetChildNode() {
        // Create a CompositeNode instance. The constructor requires a name (String).
        CompositeNode compositeNode = new CompositeNode("testNode");

        // By default the child node should be null.
        assertNull("Child node should be null before it is set", compositeNode.getChildNode());

        // Create a mock Node to act as the child.
        Node mockChild = Mockito.mock(Node.class);

        // Set the child node using the public setter.
        compositeNode.setChildNode(mockChild);

        // Verify that getChildNode returns the same instance that was set.
        Node returnedChild = compositeNode.getChildNode();
        assertSame("getChildNode should return the node that was set via setChildNode", mockChild, returnedChild);
    }
}
