package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class CompositeNode_equals_3_SBTest {

    @Test
    public void testEquals() throws Exception {
        // Create two CompositeNode instances with no childNode set (null)
        CompositeNode node1 = new CompositeNode();
        CompositeNode node2 = new CompositeNode();

        // Both have null childNode -> should be equal (assuming super.equals is true)
        assertTrue("Both nodes with null childNode should be equal", node1.equals(node2));

        // Prepare a child node to be shared
        CompositeNode sharedChild = new CompositeNode();

        // Use reflection to set the private 'childNode' field
        Field childField = CompositeNode.class.getDeclaredField("childNode");
        childField.setAccessible(true);
        childField.set(node1, sharedChild);
        childField.set(node2, sharedChild);

        // Both nodes now reference the same childNode -> should be equal
        assertTrue("Both nodes with the same childNode should be equal", node1.equals(node2));

        // Change node2's childNode to a different instance
        CompositeNode differentChild = new CompositeNode();
        childField.set(node2, differentChild);

        // Nodes have different childNode values -> should not be equal
        assertFalse("Nodes with different childNode values should not be equal", node1.equals(node2));

        // Equality should be false when compared with an object of another type
        assertFalse("CompositeNode should not be equal to an object of a different class", node1.equals("some string"));
    }
}
