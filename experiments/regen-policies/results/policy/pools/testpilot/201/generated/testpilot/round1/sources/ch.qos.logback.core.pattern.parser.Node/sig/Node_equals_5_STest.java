package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.*;

public class Node_equals_5_STest {

    @Test
    public void testEquals() {
        // basic reflexive check
        Node n1 = new Node(1, "foo");
        assertTrue("Node should be equal to itself", n1.equals(n1));

        // equal nodes with same type and token, no children
        Node n2 = new Node(1, "foo");
        assertTrue("Nodes with same type and token should be equal", n1.equals(n2));
        assertTrue("Equality should be symmetric", n2.equals(n1));

        // comparison with null
        assertFalse("Node should not be equal to null", n1.equals(null));

        // different type
        Node nDiffType = new Node(2, "foo");
        assertFalse("Nodes with different type should not be equal", n1.equals(nDiffType));

        // different token
        Node nDiffToken = new Node(1, "bar");
        assertFalse("Nodes with different token should not be equal", n1.equals(nDiffToken));

        // same type and token but different children
        Node nWithChild = new Node(1, "foo");
        nWithChild.addChild(new Node(3, "child"));
        assertFalse("Nodes with different children should not be equal", n1.equals(nWithChild));

        // both have identical children
        Node n1Child = new Node(1, "foo");
        Node child1 = new Node(3, "child");
        n1Child.addChild(child1);

        Node n2Child = new Node(1, "foo");
        Node child2 = new Node(3, "child");
        n2Child.addChild(child2);

        assertTrue("Nodes with identical children should be equal", n1Child.equals(n2Child));
        assertTrue("Symmetry with children", n2Child.equals(n1Child));
    }
}
