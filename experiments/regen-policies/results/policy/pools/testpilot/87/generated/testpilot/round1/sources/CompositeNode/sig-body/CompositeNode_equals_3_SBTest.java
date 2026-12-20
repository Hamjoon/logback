package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CompositeNode#equals(Object)}.
 *
 * The test covers the following scenarios in a single @Test method:
 * <ul>
 *   <li>Equality when both instances have the same non‑null child node.</li>
 *   <li>Equality when both instances have a {@code null} child node.</li>
 *   <li>Inequality when the child nodes differ.</li>
 *   <li>Inequality when the argument is not a {@link CompositeNode}.</li>
 * </ul>
 */
public class CompositeNode_equals_3_SBTest {

    @Test
    public void testEquals() {
        // ---- same non‑null child node ---------------------------------------
        Node sharedChild = Mockito.mock(Node.class);
        // make the mock's equals behave like identity (default Mockito behavior)
        CompositeNode nodeA = new CompositeNode(sharedChild);
        CompositeNode nodeB = new CompositeNode(sharedChild);
        assertTrue("Nodes with the same child should be equal", nodeA.equals(nodeB));
        assertTrue("Symmetric equality failed", nodeB.equals(nodeA));

        // ---- both child nodes are null ---------------------------------------
        CompositeNode nodeNullA = new CompositeNode(null);
        CompositeNode nodeNullB = new CompositeNode(null);
        assertTrue("Nodes with null children should be equal", nodeNullA.equals(nodeNullB));

        // ---- different child nodes -------------------------------------------
        Node otherChild = Mockito.mock(Node.class);
        CompositeNode nodeC = new CompositeNode(otherChild);
        assertFalse("Nodes with different children must not be equal", nodeA.equals(nodeC));

        // ---- argument of a different type ------------------------------------
        assertFalse("CompositeNode must not be equal to an object of another type",
                nodeA.equals("some string"));
    }
}
