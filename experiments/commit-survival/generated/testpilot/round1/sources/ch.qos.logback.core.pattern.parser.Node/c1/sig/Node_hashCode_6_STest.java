package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_hashCode_6_STest {

    @Test
    public void testHashCode() {
        // Create two nodes with identical state
        Node nodeA = new Node(10, "value");
        Node nodeB = new Node(10, "value");

        // hashCode must be deterministic
        int firstHash = nodeA.hashCode();
        assertEquals(firstHash, nodeA.hashCode());

        // Two equal nodes must have the same hashCode
        assertEquals(nodeA.hashCode(), nodeB.hashCode());

        // Change a field that participates in hashCode (value) and verify hashCode changes
        nodeB.value = "different";
        assertNotEquals(nodeA.hashCode(), nodeB.hashCode());

        // Restore the original value and verify hashCodes are equal again
        nodeB.value = "value";
        assertEquals(nodeA.hashCode(), nodeB.hashCode());

        // Add a child to nodeB – children are part of the hashCode computation
        Node child = new Node(20, "child");
        nodeB.children.add(child);
        assertNotEquals(nodeA.hashCode(), nodeB.hashCode());

        // Adding the same child to nodeA should make the hashCodes equal again
        nodeA.children.add(new Node(20, "child"));
        assertEquals(nodeA.hashCode(), nodeB.hashCode());
    }
}
