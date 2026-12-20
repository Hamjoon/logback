package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.CompositeNode;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CompositeNode#setChildNode(Node)}.
 */
public class CompositeNode_setChildNode_2_STest {

    @Test
    public void testSetChildNode() {
        // Create the CompositeNode under test
        CompositeNode composite = new CompositeNode();

        // 1. Set a first child and verify it is stored
        Node firstChild = Mockito.mock(Node.class);
        composite.setChildNode(firstChild);
        assertSame("The first child should be stored", firstChild, composite.getChildNode());

        // 2. Replace the child with a second one and verify replacement
        Node secondChild = Mockito.mock(Node.class);
        composite.setChildNode(secondChild);
        assertSame("The second child should replace the first", secondChild, composite.getChildNode());

        // 3. Set the child to null and verify that the reference is cleared
        composite.setChildNode(null);
        assertNull("The child reference should be cleared when set to null", composite.getChildNode());
    }
}
