package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Node;
import ch.qos.logback.core.subst.LiteralNode;
import org.junit.Test;
import static org.junit.Assert.*;

public class Node_equals_6_STest {

    @Test
    public void testEquals() {
        // two LiteralNode instances with the same literal should be equal
        LiteralNode nodeA = new LiteralNode("same");
        LiteralNode nodeB = new LiteralNode("same");

        // a LiteralNode with a different literal should not be equal
        LiteralNode nodeC = new LiteralNode("different");

        // equality with itself
        assertTrue(nodeA.equals(nodeA));

        // symmetric equality
        assertTrue(nodeA.equals(nodeB));
        assertTrue(nodeB.equals(nodeA));

        // hashCode must be consistent with equals
        assertEquals(nodeA.hashCode(), nodeB.hashCode());

        // inequality with different content
        assertFalse(nodeA.equals(nodeC));
        assertFalse(nodeC.equals(nodeA));

        // inequality with null
        assertFalse(nodeA.equals(null));

        // inequality with an object of another type
        assertFalse(nodeA.equals("some string"));
    }
}
