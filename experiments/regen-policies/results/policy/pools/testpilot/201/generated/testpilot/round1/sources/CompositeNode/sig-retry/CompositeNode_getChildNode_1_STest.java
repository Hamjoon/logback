package ch.qos.logback.core.pattern.parser;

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
        // Arrange: create a CompositeNode with a name and a mock child Node
        CompositeNode compositeNode = new CompositeNode("testComposite");
        Node mockChild = Mockito.mock(Node.class);

        // Act: set the mock child on the composite node
        compositeNode.setChildNode(mockChild);

        // Assert: getChildNode should return the same instance that was set
        Node returnedChild = compositeNode.getChildNode();
        assertThat("CompositeNode should return the child that was set",
                returnedChild, Matchers.sameInstance(mockChild));
    }
}
