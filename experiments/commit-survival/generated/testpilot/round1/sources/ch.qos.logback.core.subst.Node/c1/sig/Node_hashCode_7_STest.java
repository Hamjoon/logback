package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Node;
import ch.qos.logback.core.subst.LiteralNode;
import org.junit.Test;
import static org.junit.Assert.*;

public class Node_hashCode_7_STest {

    @Test
    public void testHashCode() {
        // Two nodes with the same token should be equal and therefore have the same hash code
        LiteralNode node1 = new LiteralNode("sameToken");
        LiteralNode node2 = new LiteralNode("sameToken");

        // A node with a different token should not be equal and should (in practice) have a different hash code
        LiteralNode node3 = new LiteralNode("differentToken");

        // Equality checks (sanity)
        assertEquals(node1, node2);
        assertNotEquals(node1, node3);

        // Hash code contract: equal objects must have identical hash codes
        assertEquals(node1.hashCode(), node2.hashCode());

        // While different objects are not required to have different hash codes,
        // in this implementation they do; we assert this to catch regressions.
        assertNotEquals(node1.hashCode(), node3.hashCode());

        // Consistency: repeated calls must return the same value
        int firstHash = node1.hashCode();
        assertEquals(firstHash, node1.hashCode());
        assertEquals(firstHash, node1.hashCode());
    }
}
