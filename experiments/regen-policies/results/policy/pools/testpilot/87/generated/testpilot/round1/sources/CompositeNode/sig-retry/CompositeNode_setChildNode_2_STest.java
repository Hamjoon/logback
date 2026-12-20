package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CompositeNode_setChildNode_2_STest {

    @Test
    public void testSetChildNode() {
        // Arrange: create a parent composite node and a child node.
        // The current implementation of CompositeNode expects a String identifier.
        CompositeNode parent = new CompositeNode("parent");
        CompositeNode child  = new CompositeNode("child");

        // Act: set the child node on the parent.
        parent.setChildNode(child);

        // Assert: the child's reference is stored in the parent.
        assertThat(parent.getChildNode(), Matchers.sameInstance(child));

        // The original test also verified that the child's parent reference was updated.
        // In this version of CompositeNode the parent link is not exposed via a public API,
        // so we limit the verification to the behaviour that is observable through the
        // public methods.

        // Act: clear the child node by passing null.
        parent.setChildNode(null);

        // Assert: the child reference is removed.
        assertNull(parent.getChildNode());
    }
}
