package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.CompositeNode;
import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class CompositeNode_setChildNode_2_SBTest {

    @Test
    public void testSetChildNode() {
        // Arrange: create a CompositeNode (the constructor requires a name/pattern) and a mock child Node
        CompositeNode composite = new CompositeNode("testPattern");
        Node mockChild = Mockito.mock(Node.class);

        // Act: set the child node
        composite.setChildNode(mockChild);

        // Assert: the child node is stored correctly
        assertThat(composite.getChildNode(), Matchers.sameInstance(mockChild));

        // Act: set the child node to null
        composite.setChildNode(null);

        // Assert: the child node is now null
        assertNull("Child node should be null after setting null", composite.getChildNode());
    }
}
