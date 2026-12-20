package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CompositeNode#equals(Object)}.
 */
public class CompositeNode_equals_3_SBTest {

    /**
     * Helper method to create a {@link CompositeNode} with a given name.
     * The constructor of {@link CompositeNode} requires a {@code String}
     * argument (the node's name). All test instances use the same name so
     * that the name does not affect the equality outcome – only the
     * {@code childNode} field is relevant for the scenarios covered here.
     */
    private CompositeNode newNode() {
        return new CompositeNode("testNode");
    }

    @Test
    public void testEquals() {
        // -----------------------------------------------------------------
        // 1. Both nodes have a null childNode – should be equal.
        // -----------------------------------------------------------------
        CompositeNode cnNullA = newNode();
        CompositeNode cnNullB = newNode();
        assertTrue("CompositeNodes with null childNode must be equal", cnNullA.equals(cnNullB));
        assertTrue("Symmetry check failed for null childNode", cnNullB.equals(cnNullA));

        // -----------------------------------------------------------------
        // 2. Both nodes share the same (non‑null) childNode – should be equal.
        // -----------------------------------------------------------------
        Node sharedChild = Mockito.mock(Node.class);
        CompositeNode cnSharedA = newNode();
        CompositeNode cnSharedB = newNode();
        cnSharedA.setChildNode(sharedChild);
        cnSharedB.setChildNode(sharedChild);
        assertTrue("CompositeNodes with the same childNode must be equal", cnSharedA.equals(cnSharedB));
        assertTrue("Symmetry check failed for same childNode", cnSharedB.equals(cnSharedA));

        // -----------------------------------------------------------------
        // 3. Nodes have different childNode instances – should NOT be equal.
        // -----------------------------------------------------------------
        Node childOne = Mockito.mock(Node.class);
        Node childTwo = Mockito.mock(Node.class);
        CompositeNode cnDiffA = newNode();
        CompositeNode cnDiffB = newNode();
        cnDiffA.setChildNode(childOne);
        cnDiffB.setChildNode(childTwo);
        // By default, Mockito mocks use reference equality for equals, so they are different.
        assertFalse("CompositeNodes with different childNode must not be equal", cnDiffA.equals(cnDiffB));
        assertFalse("Symmetry check failed for different childNode", cnDiffB.equals(cnDiffA));

        // -----------------------------------------------------------------
        // 4. Comparison with an object of another type – must return false.
        // -----------------------------------------------------------------
        assertFalse("CompositeNode must not be equal to an unrelated object", cnNullA.equals("some string"));
    }
}
