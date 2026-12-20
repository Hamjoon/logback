package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.LiteralNode;
import ch.qos.logback.core.subst.PropertyNode;
import org.junit.Test;

import static org.junit.Assert.*;

public class Node_equals_6_STest {

    @Test
    public void testEquals() {
        // same concrete type, same content
        Node literalA = new LiteralNode("same");
        Node literalB = new LiteralNode("same");
        // same concrete type, different content
        Node literalDiff = new LiteralNode("different");
        // different concrete type
        Node property = new PropertyNode("same", null);

        // reflexive
        assertTrue(literalA.equals(literalA));

        // symmetric & equal content
        assertTrue(literalA.equals(literalB));
        assertTrue(literalB.equals(literalA));

        // unequal content
        assertFalse(literalA.equals(literalDiff));

        // different concrete class
        assertFalse(literalA.equals(property));

        // null comparison
        assertFalse(literalA.equals(null));
    }
}
