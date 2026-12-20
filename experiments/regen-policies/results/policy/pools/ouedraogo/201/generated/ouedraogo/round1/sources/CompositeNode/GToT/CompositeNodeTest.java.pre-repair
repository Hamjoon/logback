package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;

/**
 * Unit tests for {@link CompositeNode}.
 *
 * The tests cover:
 *   – basic getter / setter behaviour,
 *   – equality contract (including edge cases),
 *   – hashCode consistency,
 *   – toString variations (with/without child and with a next node).
 */
public class CompositeNodeTest {

    /** Helper to create a simple child node (a SimpleKeywordNode). */
    private SimpleKeywordNode createChild(String keyword) {
        // SimpleKeywordNode constructor: (int type, Object value)
        // The constant for a normal keyword node is Node.SIMPLE_KEYWORD (not exposed here),
        // but we can use any int – the value matters only for equals/toString in this test.
        return new SimpleKeywordNode(Node.SIMPLE_KEYWORD, keyword);
    }

    @Test
    public void testGetAndSetChildNode() {
        CompositeNode cn = new CompositeNode("composite");
        assertNull("Initially childNode should be null", cn.getChildNode());

        SimpleKeywordNode child = createChild("child");
        cn.setChildNode(child);
        assertSame("Getter must return the same instance that was set", child, cn.getChildNode());

        // setting null should clear the reference
        cn.setChildNode(null);
        assertNull("After setting null, childNode must be null", cn.getChildNode());
    }

    @Test
    public void testEquals_SameInstance() {
        CompositeNode cn = new CompositeNode("kw");
        assertTrue("Object must be equal to itself", cn.equals(cn));
    }

    @Test
    public void testEquals_Null() {
        CompositeNode cn = new CompositeNode("kw");
        assertFalse("Object must not be equal to null", cn.equals(null));
    }

    @Test
    public void testEquals_DifferentClass() {
        CompositeNode cn = new CompositeNode("kw");
        Node other = new Node(); // plain Node, not a CompositeNode
        assertFalse("CompositeNode must not be equal to a plain Node", cn.equals(other));
    }

    @Test
    public void testEquals_SameKeywordSameChild() {
        CompositeNode a = new CompositeNode("kw");
        CompositeNode b = new CompositeNode("kw");

        SimpleKeywordNode child = createChild("child");
        a.setChildNode(child);
        b.setChildNode(child); // same instance

        assertTrue("Both CompositeNode objects have same keyword and same child", a.equals(b));
        assertTrue("Equality must be symmetric", b.equals(a));
    }

    @Test
    public void testEquals_SameKeywordDifferentChild() {
        CompositeNode a = new CompositeNode("kw");
        CompositeNode b = new CompositeNode("kw");

        a.setChildNode(createChild("child1"));
        b.setChildNode(createChild("child2"));

        assertFalse("Different child nodes should make CompositeNode objects unequal", a.equals(b));
    }

    @Test
    public void testEquals_OneChildNullOtherNot() {
        CompositeNode a = new CompositeNode("kw");
        CompositeNode b = new CompositeNode("kw");

        a.setChildNode(createChild("child"));
        // b leaves childNode null

        assertFalse("One null child vs non‑null child must be unequal", a.equals(b));
        assertFalse("Symmetric check", b.equals(a));
    }

    @Test
    public void testEquals_BothChildrenNull() {
        CompositeNode a = new CompositeNode("kw");
        CompositeNode b = new CompositeNode("kw");
        // both have null childNode
        assertTrue("Both have null childNode, should be equal", a.equals(b));
    }

    @Test
    public void testHashCode_ConsistencyWithEquals() {
        CompositeNode a = new CompositeNode("kw");
        CompositeNode b = new CompositeNode("kw");

        SimpleKeywordNode child = createChild("child");
        a.setChildNode(child);
        b.setChildNode(child);

        assertTrue("Objects are equal", a.equals(b));
        assertEquals("Equal objects must have identical hashCode", a.hashCode(), b.hashCode());
    }

    @Test
    public void testToString_WithChild() {
        CompositeNode cn = new CompositeNode("kw");
        SimpleKeywordNode child = createChild("child");
        cn.setChildNode(child);

        String result = cn.toString();

        assertTrue("toString must contain the prefix", result.startsWith("CompositeNode("));
        assertTrue("toString must contain child node representation", result.contains(child.toString()));
        assertTrue("toString must close the parenthesis", result.contains(")"));
        // No next node set – printNext() should be empty
        assertFalse("Result must not contain 'null' when child is present", result.contains("no child"));
    }

    @Test
    public void testToString_NoChild() {
        CompositeNode cn = new CompositeNode("kw");
        // childNode stays null
        String result = cn.toString();

        assertTrue("When no child, toString must contain the literal text", result.contains("CompositeNode(no child)"));
        // Ensure it does not contain parentheses with a child representation
        assertFalse("Should not contain '(' after the literal when there is no child", result.matches(".*CompositeNode\\(.*\\).*"));
    }

    @Test
    public void testToString_WithNextNode() {
        CompositeNode cn = new CompositeNode("kw");
        SimpleKeywordNode child = createChild("child");
        cn.setChildNode(child);

        // Create a dummy next node
        SimpleKeywordNode next = createChild("next");
        cn.setNext(next);

        String result = cn.toString();

        // The string should end with the next node's toString()
        assertTrue("Result must contain the next node representation", result.endsWith(next.toString()));
    }
}
