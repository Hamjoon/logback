package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.CompositeNode;
import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.assertSame;
import org.mockito.Mockito;

public class CompositeNode_getChildNode_1_SBTest {

    @Test
    public void testGetChildNode() {
        // Arrange: create a mock Node to act as the child
        Node mockChild = Mockito.mock(Node.class);

        // Act: construct a CompositeNode with the mock child
        CompositeNode compositeNode = new CompositeNode(mockChild);

        // Assert: getChildNode should return the exact same instance that was supplied
        Node returnedChild = compositeNode.getChildNode();
        assertSame("CompositeNode#getChildNode should return the child node passed to the constructor",
                mockChild, returnedChild);
    }
}
