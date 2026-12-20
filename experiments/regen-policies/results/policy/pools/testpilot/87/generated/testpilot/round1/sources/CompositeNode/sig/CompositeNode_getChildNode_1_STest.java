package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CompositeNode#getChildNode()}.
 */
public class CompositeNode_getChildNode_1_STest {

    @Test
    public void testGetChildNode() {
        // Create a CompositeNode with no children – the child node should be null.
        CompositeNode composite = new CompositeNode();
        assertNull("Expected null when no child has been added", composite.getChildNode());

        // Add a mock child node.
        Node mockChild = Mockito.mock(Node.class);
        composite.addChild(mockChild);

        // After adding, getChildNode should return the same instance that was added.
        assertSame("getChildNode should return the node that was added", mockChild, composite.getChildNode());

        // Adding a second child should not change the first child returned by getChildNode
        // (CompositeNode stores only the first child as the primary child node).
        Node secondMock = Mockito.mock(Node.class);
        composite.addChild(secondMock);
        assertSame("getChildNode should still return the first child after adding a second one",
                mockChild, composite.getChildNode());
    }
}
