package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_equals_5_SBTest {

    @Test
    public void testEquals() {
        // basic equality (same instance)
        Node n1 = new Node(1, "value");
        assertTrue("Node should be equal to itself", n1.equals(n1));

        // equal nodes (same type, same value, no next)
        Node n2 = new Node(1, "value");
        assertTrue("Nodes with same type and value should be equal", n1.equals(n2));
        assertTrue("Symmetric equality", n2.equals(n1));

        // different type
        Node nDiffType = new Node(2, "value");
        assertFalse("Nodes with different type must not be equal", n1.equals(nDiffType));

        // different value
        Node nDiffValue = new Node(1, "other");
        assertFalse("Nodes with different value must not be equal", n1.equals(nDiffValue));

        // both have null next – already covered, but repeat for clarity
        n1.next = null;
        n2.next = null;
        assertTrue("Nodes with null next should be equal", n1.equals(n2));

        // equal next chain
        Node n1Next = new Node(0, "next");
        Node n2Next = new Node(0, "next");
        n1.next = n1Next;
        n2.next = n2Next;
        assertTrue("Nodes with equal next nodes should be equal", n1.equals(n2));

        // different next node (different type)
        Node nDiffNext = new Node(3, "next");
        n2.next = nDiffNext;
        assertFalse("Nodes with different next nodes must not be equal", n1.equals(n2));

        // different next node (same type/value but deeper inequality)
        Node deep1 = new Node(0, "deep");
        deep1.next = new Node(0, "leaf");
        Node deep2 = new Node(0, "deep");
        deep2.next = new Node(0, "differentLeaf");
        n1.next = deep1;
        n2.next = deep2;
        assertFalse("Nodes with unequal deeper next chains must not be equal", n1.equals(n2));

        // compare with null and unrelated type
        assertFalse("Node must not be equal to null", n1.equals(null));
        assertFalse("Node must not be equal to an object of another class", n1.equals("some string"));
    }
}
