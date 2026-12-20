package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.CompositeNode;
import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class CompositeNode_getChildNode_1_SBTest {

    @Test
    public void testGetChildNode() {
        // Arrange: create a CompositeNode with the required constructor argument and a mock child Node
        CompositeNode composite = new CompositeNode("dummy");
        Node mockChild = Mockito.mock(Node.class);

        // Act: set the child node and retrieve it
        composite.setChildNode(mockChild);
        Node retrieved = composite.getChildNode();

        // Assert: the retrieved node should be the same instance that was set
        assertSame("CompositeNode should return the child node that was set", mockChild, retrieved);
        // Additional Hamcrest assertion for readability
        assertThat(retrieved, Matchers.sameInstance(mockChild));
    }
}
