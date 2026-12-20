package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.CompositeNode;
import ch.qos.logback.core.pattern.parser.LiteralNode;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompositeNode_equals_3_STest {

    @Test
    public void testEquals() {
        // Reflexivity
        CompositeNode nodeA = new CompositeNode();
        assertTrue("CompositeNode should be equal to itself", nodeA.equals(nodeA));

        // Null and different type handling
        assertFalse("CompositeNode should not be equal to null", nodeA.equals(null));
        assertFalse("CompositeNode should not be equal to an unrelated type", nodeA.equals("some string"));

        // Inequality when children differ
        CompositeNode nodeB = new CompositeNode();
        nodeA.addChild(new LiteralNode("first"));
        assertFalse("CompositeNode with children should not equal one without children", nodeA.equals(nodeB));

        // Equality when children are the same (by value)
        nodeB.addChild(new LiteralNode("first"));
        assertTrue("CompositeNode instances with identical children should be equal", nodeA.equals(nodeB));
        assertTrue("Equality should be symmetric", nodeB.equals(nodeA));

        // Inequality when children differ in content
        CompositeNode nodeC = new CompositeNode();
        nodeC.addChild(new LiteralNode("different"));
        assertFalse("CompositeNode with different child content should not be equal", nodeA.equals(nodeC));

        // Inequality when children differ in order (if order matters)
        CompositeNode nodeD = new CompositeNode();
        nodeD.addChild(new LiteralNode("second"));
        nodeD.addChild(new LiteralNode("first"));
        CompositeNode nodeE = new CompositeNode();
        nodeE.addChild(new LiteralNode("first"));
        nodeE.addChild(new LiteralNode("second"));
        // The actual equals implementation in Logback treats order as significant,
        // so we expect inequality when order differs.
        assertFalse("CompositeNode should consider child order in equality", nodeD.equals(nodeE));
    }
}
