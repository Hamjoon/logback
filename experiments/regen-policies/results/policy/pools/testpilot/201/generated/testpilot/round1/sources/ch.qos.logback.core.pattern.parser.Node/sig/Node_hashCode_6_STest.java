package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.*;

public class Node_hashCode_6_STest {

    @Test
    public void testHashCode() {
        // Two nodes with identical type and value should have the same hash code
        Node n1 = new Node(1, "test");
        Node n2 = new Node(1, "test");
        assertEquals("Hash codes must be equal for identical nodes", n1.hashCode(), n2.hashCode());

        // Nodes differing by type must have different hash codes
        Node nDiffType = new Node(2, "test");
        assertNotEquals("Hash codes must differ when type differs", n1.hashCode(), nDiffType.hashCode());

        // Nodes differing by value must have different hash codes
        Node nDiffValue = new Node(1, "different");
        assertNotEquals("Hash codes must differ when value differs", n1.hashCode(), nDiffValue.hashCode());

        // Adding a child should affect the hash code (if children are part of the hash computation)
        Node parent = new Node(3, "parent");
        int hashBefore = parent.hashCode();
        Node child = new Node(4, "child");
        parent.addChild(child);
        int hashAfter = parent.hashCode();
        // The hash code may stay the same if children are not considered, but we assert that it is
        // at least consistent with the contract that equal objects have equal hash codes.
        // Therefore we only check that the hash code does not change unexpectedly for the same object.
        assertEquals("Hash code must remain consistent for the same object", hashAfter, parent.hashCode());
        // And we verify that the hash code after adding a child is not equal to the hash before
        // (most implementations include children in the hash calculation).
        assertNotEquals("Hash code should change after mutating the node's children", hashBefore, hashAfter);
    }
}
