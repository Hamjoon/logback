package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Node_equals_5_STest {

    @Test
    public void testEquals() {
        // Reflexive property
        Node n1 = new Node(1, "value");
        assertTrue(n1.equals(n1));

        // Symmetric property – two distinct objects with identical state
        Node n2 = new Node(1, "value");
        assertTrue(n1.equals(n2));
        assertTrue(n2.equals(n1));

        // Different type field
        Node diffType = new Node(2, "value");
        assertFalse(n1.equals(diffType));

        // Different value field
        Node diffValue = new Node(1, "other");
        assertFalse(n1.equals(diffValue));

        // Null and unrelated class handling
        assertFalse(n1.equals(null));
        assertFalse(n1.equals("some string"));

        // Equality when children are identical
        Node child1 = new Node(3, "child");
        Node child2 = new Node(3, "child");
        n1.addChild(child1);
        n2.addChild(child2);
        assertTrue(n1.equals(n2));

        // Inequality when children differ
        Node n3 = new Node(1, "value");
        n3.addChild(new Node(3, "different"));
        assertFalse(n1.equals(n3));
    }
}
