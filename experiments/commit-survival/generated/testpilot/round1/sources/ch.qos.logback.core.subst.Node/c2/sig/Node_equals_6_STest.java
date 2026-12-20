package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Node;
import ch.qos.logback.core.subst.LiteralNode;
import org.junit.Test;
import static org.junit.Assert.*;

public class Node_equals_6_STest {

    @Test
    public void testEquals() {
        // two LiteralNode instances with the same literal should be equal
        LiteralNode nodeA1 = new LiteralNode("sameLiteral");
        LiteralNode nodeA2 = new LiteralNode("sameLiteral");

        // a LiteralNode with a different literal should not be equal
        LiteralNode nodeB = new LiteralNode("differentLiteral");

        // equality with null must be false
        assertFalse(nodeA1.equals(null));

        // equality with an object of a different type must be false
        assertFalse(nodeA1.equals("sameLiteral"));

        // reflexive
        assertTrue(nodeA1.equals(nodeA1));

        // symmetric and consistent for equal objects
        assertTrue(nodeA1.equals(nodeA2));
        assertTrue(nodeA2.equals(nodeA1));

        // unequal objects
        assertFalse(nodeA1.equals(nodeB));
        assertFalse(nodeB.equals(nodeA1));
    }
}
