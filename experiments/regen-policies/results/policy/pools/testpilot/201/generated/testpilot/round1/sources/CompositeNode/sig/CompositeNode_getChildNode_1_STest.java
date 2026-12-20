package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.CompositeNode;
import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link CompositeNode#getChildNode()}.
 */
public class CompositeNode_getChildNode_1_STest {

    @Test
    public void testGetChildNode() {
        // Arrange: create a CompositeNode and a mock child Node
        CompositeNode compositeNode = new CompositeNode();
        Node mockChild = Mockito.mock(Node.class);

        // Act: add the mock child to the composite node
        compositeNode.addChild(mockChild);

        // Assert: getChildNode should return the same instance that was added
        Node returnedChild = compositeNode.getChildNode();
        assertThat("CompositeNode should return the child that was added",
                returnedChild, Matchers.sameInstance(mockChild));
    }
}
