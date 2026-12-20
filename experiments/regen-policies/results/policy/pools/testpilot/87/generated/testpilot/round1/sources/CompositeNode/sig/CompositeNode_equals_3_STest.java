package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.CompositeNode;
import ch.qos.logback.core.pattern.parser.LiteralNode;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompositeNode_equals_3_STest {

    @Test
    public void testEquals() {
        // two CompositeNode instances with identical children
        CompositeNode node1 = new CompositeNode();
        CompositeNode node2 = new CompositeNode();

        LiteralNode childA1 = new LiteralNode("same");
        LiteralNode childA2 = new LiteralNode("same");

        node1.addChild(childA1);
        node2.addChild(childA2);

        // equality with same structure
        assertTrue(node1.equals(node2));
        // symmetry
        assertTrue(node2.equals(node1));
        // not equal to null
        assertFalse(node1.equals(null));
        // not equal to an object of a different type
        assertFalse(node1.equals("different type"));

        // a CompositeNode with a different child
        CompositeNode node3 = new CompositeNode();
        node3.addChild(new LiteralNode("different"));

        // inequality when internal state differs
        assertFalse(node1.equals(node3));
    }
}
