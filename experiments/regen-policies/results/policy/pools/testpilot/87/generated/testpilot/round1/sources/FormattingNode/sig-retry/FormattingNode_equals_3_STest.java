package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingNode_equals_3_STest {

    @Test
    public void testEquals() {
        // equal format info objects (min=1, max=2, leftPad=false, truncation=false)
        FormatInfo fi1 = new FormatInfo(1, 2);
        FormatInfo fi2 = new FormatInfo(1, 2);
        // different format info (different min/max and leftPad flag)
        FormatInfo fiDiff = new FormatInfo(3, 4, true, false);

        // equal child nodes
        LiteralNode child1 = new LiteralNode("abc");
        LiteralNode child2 = new LiteralNode("abc");
        // different child node
        LiteralNode childDiff = new LiteralNode("def");

        // node A and B should be equal (same formatInfo values and same child content)
        FormattingNode nodeA = new FormattingNode(fi1);
        nodeA.setChild(child1);
        FormattingNode nodeB = new FormattingNode(fi2);
        nodeB.setChild(child2);

        // node C differs in formatInfo
        FormattingNode nodeC = new FormattingNode(fiDiff);
        nodeC.setChild(child1);

        // node D differs in child node
        FormattingNode nodeD = new FormattingNode(fi1);
        nodeD.setChild(childDiff);

        // positive equality test
        assertTrue("Nodes with identical formatInfo and child should be equal", nodeA.equals(nodeB));
        // symmetry
        assertTrue("Equality should be symmetric", nodeB.equals(nodeA));

        // negative tests
        assertFalse("Nodes with different formatInfo should not be equal", nodeA.equals(nodeC));
        assertFalse("Nodes with different child should not be equal", nodeA.equals(nodeD));
        assertFalse("Node should not be equal to null", nodeA.equals(null));
        assertFalse("Node should not be equal to an object of another class", nodeA.equals("some string"));
    }
}
