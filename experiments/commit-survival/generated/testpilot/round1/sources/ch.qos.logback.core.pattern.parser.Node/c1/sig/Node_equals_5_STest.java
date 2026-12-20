package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link Node#equals(Object)}.
 *
 * The test creates several {@link Node} instances with identical and different
 * internal state and verifies the contract of {@code equals}.
 */
public class Node_equals_5_STest {

    @Test
    public void testEquals() {
        // --- basic reflexive, symmetric and null checks --------------------
        Node n1 = new Node(10, "tokenA");
        assertTrue("An object must be equal to itself", n1.equals(n1));
        assertFalse("An object must not be equal to null", n1.equals(null));
        assertFalse("An object must not be equal to an unrelated type", n1.equals("some string"));

        // --- two distinct objects with same type and token must be equal ----
        Node n2 = new Node(10, "tokenA");
        assertTrue("Different instances with same state must be equal", n1.equals(n2));
        assertTrue("Equality must be symmetric", n2.equals(n1));

        // --- changing the token makes them unequal -------------------------
        Node n3 = new Node(10, "differentToken");
        assertFalse("Different token values must break equality", n1.equals(n3));

        // --- adding identical children must preserve equality ----------------
        Node child1 = new Node(20, "child");
        Node child2 = new Node(20, "child");
        n1.addChild(child1);
        n2.addChild(child2);
        assertTrue("Nodes with identical child structures must be equal", n1.equals(n2));

        // --- adding a different child to one side must break equality -------
        Node extraChild = new Node(30, "extra");
        n1.addChild(extraChild);
        assertFalse("Nodes with different child lists must not be equal", n1.equals(n2));

        // --- ensure that the equals implementation is transitive ------------
        Node n4 = new Node(10, "tokenA");
        Node n5 = new Node(10, "tokenA");
        n4.addChild(new Node(20, "child"));
        n5.addChild(new Node(20, "child"));
        assertTrue("n4 equals n5", n4.equals(n5));
        assertTrue("n5 equals n4", n5.equals(n4));
        // transitivity check with a third equal node
        Node n6 = new Node(10, "tokenA");
        n6.addChild(new Node(20, "child"));
        assertTrue("n4 equals n6", n4.equals(n6));
        assertTrue("n5 equals n6", n5.equals(n6));
    }
}
