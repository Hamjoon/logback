package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Node;
import ch.qos.logback.core.subst.LiteralNode;
import org.junit.Test;
import static org.junit.Assert.*;

public class Node_hashCode_7_STest {

    @Test
    public void testHashCode() {
        // Two nodes with the same literal should have identical hash codes
        LiteralNode nodeA = new LiteralNode("sameValue");
        LiteralNode nodeB = new LiteralNode("sameValue");
        assertEquals("Hash codes must be equal for equal state", nodeA.hashCode(), nodeB.hashCode());

        // Nodes with different literals should (very likely) have different hash codes
        LiteralNode nodeC = new LiteralNode("differentValue");
        assertNotEquals("Hash codes should differ for different state", nodeA.hashCode(), nodeC.hashCode());

        // Hash code must be consistent across multiple invocations
        int firstHash = nodeA.hashCode();
        assertEquals("Hash code must be consistent", firstHash, nodeA.hashCode());
    }
}
