package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class CompositeNode_hashCode_4_SBTest {

    @Test
    public void testHashCode() {
        // Create a CompositeNode instance using its public no‑arg constructor.
        CompositeNode node = new CompositeNode();

        // The hashCode implementation simply delegates to super.hashCode().
        // If the superclass does not override hashCode, this is the identity hash code.
        int expected = System.identityHashCode(node);
        int actual = node.hashCode();

        // Verify that the returned hash code matches the expected identity hash code.
        assertEquals("CompositeNode.hashCode() should return the identity hash code", expected, actual);

        // Verify that repeated invocations are consistent.
        assertEquals("CompositeNode.hashCode() should be consistent across calls", actual, node.hashCode());
    }
}
