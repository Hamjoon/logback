package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.CompositeNode;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CompositeNode_setChildNode_2_STest {

    @Test
    public void testSetChildNode() {
        // Arrange: create a CompositeNode and a mock child Node
        CompositeNode compositeNode = new CompositeNode();
        Node mockChild = Mockito.mock(Node.class);

        // Act: set the child node
        compositeNode.setChildNode(mockChild);

        // Assert: the child node should be stored and retrievable
        assertSame("The child node should be the same instance that was set", mockChild, compositeNode.getChildNode());
    }
}
