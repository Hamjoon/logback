package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CompositeNodeTest {

    /*** 1. List of public methods in CompositeNode ***/
    // public Node getChildNode()
    // public void setChildNode(Node childNode)
    // public boolean equals(Object o)
    // public int hashCode()
    // public String toString()

    /*** 2. Basic functionality tests ***/

    @Test
    public void testGetSetChildNode() {
        CompositeNode cn = new CompositeNode("keyword");
        assertNull("Initially childNode should be null", cn.getChildNode());

        SimpleKeywordNode child = new SimpleKeywordNode(1, "childValue");
        cn.setChildNode(child);
        assertSame("Getter should return the node that was set", child, cn.getChildNode());

        cn.setChildNode(null);
        assertNull("Setter with null should clear childNode", cn.getChildNode());
    }

    @Test
    public void testEqualsSameInstance() {
        CompositeNode cn = new CompositeNode("kw");
        assertTrue("An object must be equal to itself", cn.equals(cn));
    }

    @Test
    public void testEqualsDifferentKeyword() {
        CompositeNode cn1 = new CompositeNode("kw1");
        CompositeNode cn2 = new CompositeNode("kw2");
        // same child (null) but different keyword -> super.equals should be false
        assertFalse("Nodes with different keywords must not be equal", cn1.equals(cn2));
    }

    @Test
    public void testEqualsBothNullChild() {
        CompositeNode cn1 = new CompositeNode("kw");
        CompositeNode cn2 = new CompositeNode("kw");
        // both have null childNode
        assertTrue("Both have null childNode and same keyword", cn1.equals(cn2));
    }

    @Test
    public void testEqualsOneNullChild() {
        CompositeNode cn1 = new CompositeNode("kw");
        CompositeNode cn2 = new CompositeNode("kw");
        cn2.setChildNode(new SimpleKeywordNode(1, "child"));
        assertFalse("One has null child, the other does not", cn1.equals(cn2));
    }

    @Test
    public void testEqualsSameChild() {
        CompositeNode cn1 = new CompositeNode("kw");
        CompositeNode cn2 = new CompositeNode("kw");
        SimpleKeywordNode child = new SimpleKeywordNode(1, "sameChild");
        cn1.setChildNode(child);
        cn2.setChildNode(new SimpleKeywordNode(1, "sameChild")); // equal by value
        assertTrue("Both have equal child nodes", cn1.equals(cn2));
    }

    @Test
    public void testEqualsDifferentChild() {
        CompositeNode cn1 = new CompositeNode("kw");
        CompositeNode cn2 = new CompositeNode("kw");
        cn1.setChildNode(new SimpleKeywordNode(1, "childA"));
        cn2.setChildNode(new SimpleKeywordNode(1, "childB"));
        assertFalse("Different child nodes make CompositeNode unequal", cn1.equals(cn2));
    }

    @Test
    public void testEqualsOtherClass() {
        CompositeNode cn = new CompositeNode("kw");
        SimpleKeywordNode other = new SimpleKeywordNode(1, "kw");
        assertFalse("CompositeNode should not be equal to an instance of another class", cn.equals(other));
    }

    @Test
    public void testHashCodeConsistency() {
        CompositeNode cn1 = new CompositeNode("kw");
        CompositeNode cn2 = new CompositeNode("kw");
        assertEquals("Equal objects must have same hashCode", cn1.hashCode(), cn2.hashCode());

        cn1.setChildNode(new SimpleKeywordNode(1, "child"));
        cn2.setChildNode(new SimpleKeywordNode(1, "child"));
        assertEquals("Equal objects with equal child must have same hashCode", cn1.hashCode(), cn2.hashCode());
    }

    @Test
    public void testToStringNoChild() {
        CompositeNode cn = new CompositeNode("kw");
        String s = cn.toString();
        assertThat(s, startsWith("CompositeNode(no child)"));
    }

    @Test
    public void testToStringWithChild() {
        CompositeNode cn = new CompositeNode("kw");
        SimpleKeywordNode child = new SimpleKeywordNode(1, "child");
        cn.setChildNode(child);
        String s = cn.toString();
        assertThat(s, containsString("CompositeNode(" + child.toString() + ")"));
    }

    @Test
    public void testToStringIncludesNextNode() {
        CompositeNode cn = new CompositeNode("kw");
        SimpleKeywordNode child = new SimpleKeywordNode(1, "child");
        cn.setChildNode(child);

        SimpleKeywordNode next = new SimpleKeywordNode(2, "next");
        cn.setNext(next); // Node#setNext is inherited

        String s = cn.toString();
        // The string should contain the representation of the next node after the child part
        assertThat(s, containsString(child.toString()));
        assertThat(s, containsString(next.toString()));
    }

    /*** 3. Edge‑case & exception scenarios ***/
    // No public methods throw checked exceptions, but we still verify behaviour with null arguments
    @Test
    public void testSetChildNodeWithNullDoesNotThrow() {
        CompositeNode cn = new CompositeNode("kw");
        // Should simply clear the childNode without throwing
        cn.setChildNode(null);
        assertNull(cn.getChildNode());
    }

    @Test
    public void testEqualsWithNullArgument() {
        CompositeNode cn = new CompositeNode("kw");
        assertFalse("equals(null) must return false", cn.equals(null));
    }
}
