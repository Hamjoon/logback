package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_hashCode_7_STest {

    @Test
    public void testHashCode() {
        // Two nodes with the same literal should have identical hash codes
        Node.LiteralNode nodeA = new Node.LiteralNode("sameValue");
        Node.LiteralNode nodeB = new Node.LiteralNode("sameValue");
        assertEquals("Hash codes must be equal for equal state", nodeA.hashCode(), nodeB.hashCode());

        // Nodes with different literals should (very likely) have different hash codes
        Node.LiteralNode nodeC = new Node.LiteralNode("differentValue");
        assertNotEquals("Hash codes should differ for different state", nodeA.hashCode(), nodeC.hashCode());

        // Hash code must be consistent across multiple invocations
        int firstHash = nodeA.hashCode();
        assertEquals("Hash code must be consistent", firstHash, nodeA.hashCode());
    }
}
