package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CompositeNode#toString()}.
 */
public class CompositeNode_toString_5_STest {

    @Test
    public void testToString() {
        // Create a CompositeNode instance
        CompositeNode compositeNode = new CompositeNode();

        // Mock two child nodes with predictable toString() results
        Node child1 = Mockito.mock(Node.class);
        Node child2 = Mockito.mock(Node.class);
        Mockito.when(child1.toString()).thenReturn("foo");
        Mockito.when(child2.toString()).thenReturn("bar");

        // Add the mocked children to the composite node
        compositeNode.addChild(child1);
        compositeNode.addChild(child2);

        // The CompositeNode's toString() should concatenate the children's strings
        assertEquals("foobar", compositeNode.toString());
    }
}
