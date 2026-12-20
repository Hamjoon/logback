package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_equals_6_STest {

    @Test
    public void testEquals() {
        // Two LiteralNode instances with the same literal should be equal
        Node n1 = new Node.LiteralNode("hello");
        Node n2 = new Node.LiteralNode("hello");
        // A LiteralNode with a different literal should not be equal
        Node n3 = new Node.LiteralNode("world");

        // equality checks
        assertTrue(n1.equals(n2));
        assertTrue(n2.equals(n1));

        // inequality checks
        assertFalse(n1.equals(n3));
        assertFalse(n1.equals(null));
        assertFalse(n1.equals("hello"));
    }
}
