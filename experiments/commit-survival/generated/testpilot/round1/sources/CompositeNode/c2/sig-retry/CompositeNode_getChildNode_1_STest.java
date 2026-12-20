package ch.qos.logback.core.pattern.parser;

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
        // The constructor requires a pattern string; an empty string is sufficient for the test.
        CompositeNode emptyComposite = new CompositeNode("");

        // Verify that a newly created CompositeNode returns null for getChildNode().
        assertNull("CompositeNode without children should return null",
                emptyComposite.getChildNode());

        // Add a mocked child node using the public add(Node) method.
        Node firstChild = Mockito.mock(Node.class);
        emptyComposite.add(firstChild);

        // The first added child should be returned.
        Node retrieved = emptyComposite.getChildNode();
        assertSame("The retrieved child should be the one that was added first",
                firstChild, retrieved);

        // Add a second child and verify that getChildNode still returns the first one.
        Node secondChild = Mockito.mock(Node.class);
        emptyComposite.add(secondChild);
        Node stillRetrieved = emptyComposite.getChildNode();
        assertSame("getChildNode should continue to return the first child even after more are added",
                firstChild, stillRetrieved);
    }
}
