package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompositeNodeTest {

    @Test
    public void testGetSetChildNode() {
        CompositeNode cn = new CompositeNode("kw");
        assertNull("Initially childNode should be null", cn.getChildNode());

        Node child = new Node();
        cn.setChildNode(child);
        assertSame("getChildNode should return the node that was set", child, cn.getChildNode());
    }

    @Test
    public void testEqualsSameKeywordNoChild() {
        CompositeNode c1 = new CompositeNode("same");
        CompositeNode c2 = new CompositeNode("same");

        assertTrue("CompositeNodes with same keyword and no child must be equal", c1.equals(c2));
        assertTrue("Symmetric equality", c2.equals(c1));
        assertEquals("Equal objects must have same hashCode", c1.hashCode(), c2.hashCode());
    }

    @Test
    public void testEqualsDifferentKeyword() {
        CompositeNode c1 = new CompositeNode("kw1");
        CompositeNode c2 = new CompositeNode("kw2");

        assertFalse("Different keywords -> not equal", c1.equals(c2));
    }

    @Test
    public void testEqualsWithSameChild() {
        CompositeNode c1 = new CompositeNode("kw");
        CompositeNode c2 = new CompositeNode("kw");

        Node child = new Node();          // default node, same instance used for both
        c1.setChildNode(child);
        c2.setChildNode(child);

        assertTrue("Both have identical child node -> should be equal", c1.equals(c2));
        assertEquals("Hash codes must match for equal objects", c1.hashCode(), c2.hashCode());
    }

    @Test
    public void testEqualsChildMismatch() {
        CompositeNode withChild = new CompositeNode("kw");
        CompositeNode withoutChild = new CompositeNode("kw");

        withChild.setChildNode(new Node());

        assertFalse("One has child, the other does not -> not equal", withChild.equals(withoutChild));
        assertFalse("Symmetric case", withoutChild.equals(withChild));
    }

    @Test
    public void testEqualsDifferentClass() {
        CompositeNode cn = new CompositeNode("kw");
        Node other = new Node();

        assertFalse("CompositeNode must not be equal to a plain Node", cn.equals(other));
    }

    @Test
    public void testHashCodeConsistency() {
        CompositeNode c1 = new CompositeNode("hash");
        CompositeNode c2 = new CompositeNode("hash");

        assertEquals("Equal objects must return identical hashCode", c1.hashCode(), c2.hashCode());

        // change internal state – add a child – hashCode should still be consistent with equals
        Node child = new Node();
        c1.setChildNode(child);
        c2.setChildNode(child);
        assertEquals("After adding equal children hashCodes must still match", c1.hashCode(), c2.hashCode());
    }

    @Test
    public void testToStringNoChild() {
        CompositeNode cn = new CompositeNode("kw");
        String s = cn.toString();

        assertTrue("String must contain the no‑child marker", s.contains("CompositeNode(no child)"));
        // When there is no next node, printNext() should contribute nothing
        assertFalse("String must not contain the word 'null' when no child and no next are set", s.contains("null"));
    }

    @Test
    public void testToStringWithChild() {
        CompositeNode cn = new CompositeNode("kw");
        SimpleKeywordNode child = new SimpleKeywordNode(Node.SIMPLE_KEYWORD, "childValue");
        cn.setChildNode(child);

        String s = cn.toString();

        assertTrue("String must contain the child representation", s.contains(child.toString()));
        assertTrue("String must start with CompositeNode(", s.startsWith("CompositeNode("));
    }

    @Test
    public void testToStringWithNextNode() {
        CompositeNode cn = new CompositeNode("kw");
        SimpleKeywordNode next = new SimpleKeywordNode(Node.SIMPLE_KEYWORD, "nextValue");
        cn.setNext(next);                       // inherited from Node

        String s = cn.toString();

        // The string must contain the representation of the next node somewhere after the CompositeNode part
        assertTrue("toString must contain the next node's toString", s.contains(next.toString()));
        // Ensure ordering – the CompositeNode part comes first
        assertTrue("CompositeNode part should appear before next node part",
                s.indexOf("CompositeNode") < s.indexOf(next.toString()));
    }

    @Test
    public void testEqualsWithDifferentChildInstancesButEqualContent() {
        CompositeNode c1 = new CompositeNode("kw");
        CompositeNode c2 = new CompositeNode("kw");

        // Two distinct Node instances that are equal according to Node.equals()
        Node child1 = new Node();
        Node child2 = new Node();   // default constructed – assumed equal

        c1.setChildNode(child1);
        c2.setChildNode(child2);

        // The result depends on Node.equals implementation; we only assert that the CompositeNode
        // respects the contract: if child nodes are equal, the CompositeNode instances are equal.
        if (child1.equals(child2)) {
            assertTrue("CompositeNodes should be equal when their children are equal", c1.equals(c2));
        } else {
            assertFalse("CompositeNodes should not be equal when their children differ", c1.equals(c2));
        }
    }
}
