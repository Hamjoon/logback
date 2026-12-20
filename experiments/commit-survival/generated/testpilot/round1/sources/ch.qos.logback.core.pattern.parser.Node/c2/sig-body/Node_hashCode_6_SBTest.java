package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.*;

public class Node_hashCode_6_SBTest {

    @Test
    public void testHashCode() {
        // Node with non‑null value
        Node node1 = new Node(5, "test");
        int expected1 = 5;
        expected1 = 31 * expected1 + "test".hashCode();
        assertEquals("Hash code should match the calculated value for non‑null value", expected1, node1.hashCode());

        // Node with null value
        Node node2 = new Node(7, null);
        int expected2 = 7;
        expected2 = 31 * expected2 + 0;
        assertEquals("Hash code should match the calculated value for null value", expected2, node2.hashCode());

        // Equality of hash codes for equal state
        Node node3 = new Node(5, "test");
        assertEquals("Nodes with same type and value must have identical hash codes", node1.hashCode(), node3.hashCode());

        // Different values should produce different hash codes (very unlikely to collide)
        Node node4 = new Node(5, "different");
        assertNotEquals("Nodes with different values should have different hash codes", node1.hashCode(), node4.hashCode());
    }
}
