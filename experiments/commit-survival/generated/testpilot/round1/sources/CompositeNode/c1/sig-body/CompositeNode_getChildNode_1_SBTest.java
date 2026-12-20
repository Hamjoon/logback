package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link CompositeNode#getChildNode()}.
 */
public class CompositeNode_getChildNode_1_SBTest {

    @Test
    public void testGetChildNode() {
        // Arrange: create a mock child node
        Node mockChild = Mockito.mock(Node.class);

        // Act: construct a CompositeNode with the mock child
        CompositeNode composite = new CompositeNode(mockChild);

        // Assert: the getter should return the exact same instance
        assertSame("CompositeNode#getChildNode() should return the child node supplied at construction",
                mockChild, composite.getChildNode());
    }
}
