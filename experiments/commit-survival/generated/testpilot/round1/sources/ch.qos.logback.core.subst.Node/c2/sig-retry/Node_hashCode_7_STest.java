package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link Node#hashCode()} ensuring that it reflects the logical state
 * (type, value and children) of a node.
 */
public class Node_hashCode_7_STest {

    /**
     * Verify that {@link Node#hashCode()} is consistent with the logical state of a node.
     * Two nodes with identical type, value and children must produce the same hash code,
     * while a change in any of those fields must affect the result.
     */
    @Test
    public void testHashCode() {
        // ---- create two identical nodes ---------------------------------------
        Node node1 = new Node(Node.Type.LITERAL, "alpha") {
            @Override
            public void evaluate(StringBuilder sb, PropertyContainer container) {
                // no‑op for the purpose of the test
            }
        };
        Node node2 = new Node(Node.Type.LITERAL, "alpha") {
            @Override
            public void evaluate(StringBuilder sb, PropertyContainer container) {
                // no‑op for the purpose of the test
            }
        };

        // they have no children yet, hash codes must be equal
        assertEquals("Hash codes of identical nodes should be equal",
                node1.hashCode(), node2.hashCode());

        // ---- modify one node (different value) --------------------------------
        Node node3 = new Node(Node.Type.LITERAL, "beta") {
            @Override
            public void evaluate(StringBuilder sb, PropertyContainer container) {
                // no‑op
            }
        };
        assertNotEquals("Different value must change hash code",
                node1.hashCode(), node3.hashCode());

        // ---- add a child to node1 and verify hash code changes ---------------
        Node child = new Node(Node.Type.LITERAL, "child") {
            @Override
            public void evaluate(StringBuilder sb, PropertyContainer container) {
                // no‑op
            }
        };
        node1.addChild(child);
        // now node1 and node2 are no longer equal in state, hash codes must differ
        assertNotEquals("Adding a child must affect hash code",
                node1.hashCode(), node2.hashCode());

        // ---- create another node with the same child hierarchy -----------------
        Node node4 = new Node(Node.Type.LITERAL, "alpha") {
            @Override
            public void evaluate(StringBuilder sb, PropertyContainer container) {
                // no‑op
            }
        };
        Node childCopy = new Node(Node.Type.LITERAL, "child") {
            @Override
            public void evaluate(StringBuilder sb, PropertyContainer container) {
                // no‑op
            }
        };
        node4.addChild(childCopy);
        // node1 and node4 now have identical structure, hash codes must match again
        assertEquals("Nodes with identical structure must have equal hash codes",
                node1.hashCode(), node4.hashCode());
    }
}
