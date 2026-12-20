package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.CompositeNode;
import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class CompositeNode_getChildNode_1_STest {

    @Test
    public void testGetChildNode() {
        // Create a CompositeNode instance
        CompositeNode composite = new CompositeNode();

        // When no child has been added, getChildNode() should return null
        assertThat(composite.getChildNode(), Matchers.nullValue());

        // Create a mock child node
        Node child = Mockito.mock(Node.class);

        // Add the mock child to the composite node
        composite.addChild(child);

        // After adding, getChildNode() should return the exact child that was added
        assertThat(composite.getChildNode(), Matchers.sameInstance(child));
    }
}
