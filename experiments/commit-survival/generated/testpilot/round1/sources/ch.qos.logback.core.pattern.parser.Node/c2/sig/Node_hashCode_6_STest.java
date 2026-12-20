package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.LiteralNode;
import org.junit.Test;
import static org.junit.Assert.*;

public class Node_hashCode_6_STest {

    @Test
    public void testHashCode() {
        // Two nodes with the same literal value should have identical hash codes
        LiteralNode nodeA1 = new LiteralNode("sameValue");
        LiteralNode nodeA2 = new LiteralNode("sameValue");
        assertEquals("Hash codes must be equal for nodes with identical state",
                nodeA1.hashCode(), nodeA2.hashCode());

        // The hash code must be stable across multiple invocations
        int firstHash = nodeA1.hashCode();
        for (int i = 0; i < 5; i++) {
            assertEquals("Hash code must be stable across calls", firstHash, nodeA1.hashCode());
        }

        // Nodes with different literal values should (very likely) have different hash codes
        LiteralNode nodeB = new LiteralNode("differentValue");
        assertNotEquals("Hash codes should differ for nodes with different state",
                nodeA1.hashCode(), nodeB.hashCode());

        // Changing the internal state of a node (by adding a child) should affect the hash code
        // (this also verifies that hashCode incorporates the children list)
        Node parent = new CompositeNode();
        parent.addChild(nodeA1);
        int hashWithChild = parent.hashCode();

        parent.addChild(nodeB);
        int hashWithTwoChildren = parent.hashCode();

        assertNotEquals("Hash code must reflect structural changes", hashWithChild, hashWithTwoChildren);
    }
}
