package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Fixed version of the test that creates {@link CompositeNode} instances using the
 * required constructor (a {@code String} argument). The rest of the test logic
 * remains unchanged and validates the {@code equals(Object)} contract.
 */
public class CompositeNode_equals_3_SBTest {

    @Test
    public void testEquals() throws Exception {
        // CompositeNode requires a pattern string in its constructor.
        CompositeNode n1 = new CompositeNode("pattern1");
        CompositeNode n2 = new CompositeNode("pattern1");

        // Both have null childNode and identical super‑class state → should be equal
        assertTrue("Both nodes with null childNode should be equal", n1.equals(n2));
        assertTrue("Symmetric equality", n2.equals(n1));

        // Prepare a mock child node
        Node childA = Mockito.mock(Node.class);
        // Access the private 'childNode' field via reflection
        Field childField = CompositeNode.class.getDeclaredField("childNode");
        childField.setAccessible(true);
        // Assign the same mock child to both CompositeNode instances
        childField.set(n1, childA);
        childField.set(n2, childA);

        // With identical non‑null childNode, equality must still hold
        assertTrue("Both nodes with the same childNode should be equal", n1.equals(n2));
        assertTrue("Symmetric equality with same childNode", n2.equals(n1));

        // Change the childNode of the second instance to a different mock
        Node childB = Mockito.mock(Node.class);
        childField.set(n2, childB);

        // Now the childNode differs → equals should return false
        assertFalse("Nodes with different childNode should not be equal", n1.equals(n2));
        assertFalse("Symmetric inequality with different childNode", n2.equals(n1));

        // Equality must also be false when compared with an object of another type
        assertFalse("CompositeNode should not be equal to an unrelated object", n1.equals("some string"));
    }
}
