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

        // Create a node with a different value (value participates in hashCode)
        Node nodeC = new Node(10, "different");
        assertNotEquals(nodeA.hashCode(), nodeC.hashCode());

        // Add a child to nodeB – children are part of the hashCode computation
        Node child = new Node(20, "child");
        nodeB.addChild(child);
        assertNotEquals(nodeA.hashCode(), nodeB.hashCode());

        // Adding the same child to nodeA should make the hashCodes equal again
        nodeA.addChild(new Node(20, "child"));
        assertEquals(nodeA.hashCode(), nodeB.hashCode());
    }
}
