package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.SimpleLiteralNode;
import org.junit.Test;
import static org.junit.Assert.*;

public class Node_equals_6_STest {

    @Test
    public void testEquals() {
        // two SimpleLiteralNode instances with the same literal should be equal
        SimpleLiteralNode nodeA = new SimpleLiteralNode("same");
        SimpleLiteralNode nodeB = new SimpleLiteralNode("same");

        // a SimpleLiteralNode with a different literal should not be equal
        SimpleLiteralNode nodeC = new SimpleLiteralNode("different");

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
