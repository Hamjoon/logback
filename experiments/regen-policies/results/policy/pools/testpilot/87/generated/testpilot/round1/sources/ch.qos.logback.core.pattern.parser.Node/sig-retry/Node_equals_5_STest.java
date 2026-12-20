package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_equals_5_STest {

    @Test
    public void testEquals() {
        // basic reflexive property
        Node n1 = new Node(Node.LITERAL, "abc");
        assertTrue("Node must be equal to itself", n1.equals(n1));

        // two distinct but equal nodes (same type, value, no children)
        Node n2 = new Node(Node.LITERAL, "abc");
        assertTrue("Nodes with same type and value must be equal", n1.equals(n2));
        assertTrue("Equality must be symmetric", n2.equals(n1));

        // comparison with null and different class
        assertFalse("Node must not be equal to null", n1.equals(null));
        assertFalse("Node must not be equal to an object of another class", n1.equals("some string"));

        // different type (use a different integer value than LITERAL)
        Node nDiffType = new Node(Node.LITERAL + 1, "abc");
        assertFalse("Nodes with different type must not be equal", n1.equals(nDiffType));

        // different value
        Node nDiffValue = new Node(Node.LITERAL, "def");
        assertFalse("Nodes with different value must not be equal", n1.equals(nDiffValue));

        // add a child to the first node – now they differ
        Node child = new Node(Node.LITERAL, "child");
        n1.getChildren().add(child);
        assertFalse("Nodes with different children lists must not be equal", n1.equals(n2));

        // make the second node have an identical child
        Node childCopy = new Node(Node.LITERAL, "child");
        n2.getChildren().add(childCopy);
        assertTrue("Nodes with identical children must be equal again", n1.equals(n2));
        assertTrue("Symmetry after adding children", n2.equals(n1));

        // modify the child of one node – equality should break again
        // replace the child in n2 with a node having a different value
        n2.getChildren().set(0, new Node(Node.LITERAL, "different"));
        assertFalse("Changing a child’s value must break equality", n1.equals(n2));
    }
}
