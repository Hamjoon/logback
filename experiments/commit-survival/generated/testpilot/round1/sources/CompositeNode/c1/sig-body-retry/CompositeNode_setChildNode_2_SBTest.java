package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.CompositeNode;
import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CompositeNode#setChildNode(Node)}.
 */
public class CompositeNode_setChildNode_2_SBTest {

    @Test
    public void testSetChildNode() {
        // Arrange: create a CompositeNode with a dummy pattern and a mock Node
        CompositeNode compositeNode = new CompositeNode("dummyPattern");
        Node mockChild = Mockito.mock(Node.class);

        // Act: set the child node
        compositeNode.setChildNode(mockChild);

        // Assert: the child node stored inside the composite node should be the same instance
        Node retrieved = compositeNode.getChildNode();
        assertThat("The child node should be the one that was set", retrieved, sameInstance(mockChild));
    }
}
