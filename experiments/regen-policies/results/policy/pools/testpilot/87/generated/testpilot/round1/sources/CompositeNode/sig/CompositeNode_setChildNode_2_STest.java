package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.CompositeNode;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CompositeNode_setChildNode_2_STest {

    @Test
    public void testSetChildNode() {
        // Arrange: create a parent composite node and a child node
        CompositeNode parent = new CompositeNode(0);
        CompositeNode child = new CompositeNode(1);

        // Act: set the child node on the parent
        parent.setChildNode(child);

        // Assert: the child's reference is stored in the parent
        assertThat(parent.getChildNode(), Matchers.sameInstance(child));
        // Assert: the child's parent reference is updated to the parent
        assertThat(child.getParent(), Matchers.sameInstance(parent));

        // Act: clear the child node by passing null
        parent.setChildNode(null);

        // Assert: the child reference is removed
        assertNull(parent.getChildNode());
    }
}
