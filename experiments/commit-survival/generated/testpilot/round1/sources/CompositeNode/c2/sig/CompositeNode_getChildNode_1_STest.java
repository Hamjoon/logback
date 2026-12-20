package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.CompositeNode;
import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CompositeNode#getChildNode()}.
 */
public class CompositeNode_getChildNode_1_STest {

    @Test
    public void testGetChildNode() {
        // Create a CompositeNode with no children – it should return null.
        CompositeNode emptyComposite = new CompositeNode();
        assertNull("CompositeNode without children should return null", emptyComposite.getChildNode());

        // Add a mocked child node.
        Node firstChild = Mockito.mock(Node.class);
        emptyComposite.addChild(firstChild);

        // The first added child should be returned.
        Node retrieved = emptyComposite.getChildNode();
        assertSame("The retrieved child should be the one that was added first", firstChild, retrieved);

        // Add a second child and verify that getChildNode still returns the first one.
        Node secondChild = Mockito.mock(Node.class);
        emptyComposite.addChild(secondChild);
        Node stillRetrieved = emptyComposite.getChildNode();
        assertSame("getChildNode should continue to return the first child even after more are added",
                firstChild, stillRetrieved);
    }
}
