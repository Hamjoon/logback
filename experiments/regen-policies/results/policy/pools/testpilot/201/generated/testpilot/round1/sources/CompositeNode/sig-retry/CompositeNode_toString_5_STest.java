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
        // CompositeNode requires a pattern string in its constructor.
        // An empty string is sufficient for this test because we only care about
        // the concatenation of its child nodes.
        CompositeNode compositeNode = new CompositeNode("");

        // Mock two child nodes with predictable toString() results
        Node child1 = Mockito.mock(Node.class);
        Node child2 = Mockito.mock(Node.class);
        Mockito.when(child1.toString()).thenReturn("foo");
        Mockito.when(child2.toString()).thenReturn("bar");

        // Add the mocked children to the composite node using the correct API
        compositeNode.add(child1);
        compositeNode.add(child2);

        // The CompositeNode's toString() should concatenate the children's strings
        assertEquals("foobar", compositeNode.toString());
    }
}
