package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link CompositeNode#setChildNode(Node)}.
 */
public class CompositeNode_setChildNode_2_STest {

    @Test
    public void testSetChildNode() {
        // Arrange: create a real (but minimal) CompositeNode instance.
        // Using CALLS_REAL_METHODS allows us to invoke the actual implementation
        // while still being able to instantiate the class even if it is abstract.
        CompositeNode compositeNode = Mockito.mock(CompositeNode.class, Mockito.CALLS_REAL_METHODS);

        // Create a mock child node.
        Node childNode = Mockito.mock(Node.class);

        // Act: set the child node.
        compositeNode.setChildNode(childNode);

        // Assert: the child node is stored and returned by getChildNode().
        // The matcher verifies that the exact same instance is returned.
        assertThat(compositeNode.getChildNode(), Matchers.sameInstance(childNode));
    }
}
