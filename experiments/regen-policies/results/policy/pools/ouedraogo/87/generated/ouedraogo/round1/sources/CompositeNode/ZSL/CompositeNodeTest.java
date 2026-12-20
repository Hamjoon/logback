package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CompositeNodeTest {

    /**
     * Helper method to create a simple child node.  The constructor of
     * {@link SimpleKeywordNode} is {@code protected}, but this test class lives
     * in the same package so it can be accessed directly.
     */
    private SimpleKeywordNode createSimpleNode(String value) {
        // Use any int for the type – the concrete value is irrelevant for the
        // behaviour we are testing.  Node.COMPOSITE_KEYWORD is a public constant.
        return new SimpleKeywordNode(Node.COMPOSITE_KEYWORD, value);
    }

    @Test
    public void testInitialChildIsNull() {
        CompositeNode cn = new CompositeNode("keyword");
        assertNull("A newly created CompositeNode must have a null childNode", cn.getChildNode());
    }

    @Test
    public void testSetAndGetChildNode() {
        CompositeNode cn = new CompositeNode("kw");
        SimpleKeywordNode child = createSimpleNode("child");
        cn.setChildNode(child);
        assertSame("setChildNode should store the exact instance", child, cn.getChildNode());
    }

    @Test
    public void testEqualsSelf() {
        CompositeNode cn = new CompositeNode("self");
        assertTrue("CompositeNode must be equal to itself", cn.equals(cn));
    }

    @Test
    public void testEqualsWithDifferentClass() {
        CompositeNode cn = new CompositeNode("kw");
        Node other = new Node(); // plain Node, not a CompositeNode
        assertFalse("CompositeNode must not be equal to an object of another class", cn.equals(other));
    }

    @Test
    public void testEqualsBothWithoutChild() {
        CompositeNode a = new CompositeNode("same");
        CompositeNode b = new CompositeNode("same");
        assertTrue("Both CompositeNode instances have null childNode and same keyword", a.equals(b));
        assertTrue("Equality must be symmetric", b.equals(a));
    }

    @Test
    public void testEqualsWithSameChild() {
        CompositeNode a = new CompositeNode("kw");
        CompositeNode b = new CompositeNode("kw");

        SimpleKeywordNode child = createSimpleNode("c");
        a.setChildNode(child);
        // Use a different instance that is equal (SimpleKeywordNode's equals checks type/value)
        SimpleKeywordNode childCopy = createSimpleNode("c");
        b.setChildNode(childCopy);

        assertTrue("CompositeNode objects with equal child nodes should be equal", a.equals(b));
        assertTrue("Equality must be symmetric", b.equals(a));
    }

    @Test
    public void testEqualsDifferentChild() {
        CompositeNode a = new CompositeNode("kw");
        CompositeNode b = new CompositeNode("kw");

        a.setChildNode(createSimpleNode("c1"));
        b.setChildNode(createSimpleNode("c2"));

        assertFalse("CompositeNode objects with different child nodes must not be equal", a.equals(b));
    }

    @Test
    public void testEqualsNullChildVsNonNullChild() {
        CompositeNode a = new CompositeNode("kw");
        CompositeNode b = new CompositeNode("kw");
        b.setChildNode(createSimpleNode("c"));
        assertFalse("A null childNode must not be equal to a non‑null childNode", a.equals(b));
        assertFalse("Symmetric check – non‑null vs null childNode", b.equals(a));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        CompositeNode a = new CompositeNode("hash");
        CompositeNode b = new CompositeNode("hash");
        SimpleKeywordNode child = createSimpleNode("child");
        a.setChildNode(child);
        b.setChildNode(createSimpleNode("child")); // equal child

        assertTrue("Objects that are equal must have the same hashCode", a.equals(b));
        assertEquals("Hash codes must be identical for equal objects", a.hashCode(), b.hashCode());
    }

    @Test
    public void testToStringWithoutChild() {
        CompositeNode cn = new CompositeNode("test");
        // No child and no next node
        String s = cn.toString();
        assertThat(s, startsWith("CompositeNode(no child)"));
        // printNext() should contribute nothing when there is no next node
        assertEquals("CompositeNode(no child)", s);
    }

    @Test
    public void testToStringWithChildAndNext() {
        CompositeNode cn = new CompositeNode("top");
        SimpleKeywordNode child = createSimpleNode("childValue");
        cn.setChildNode(child);

        // Create a next node and link it
        SimpleKeywordNode next = createSimpleNode("nextValue");
        cn.setNext(next);

        String result = cn.toString();

        // The string must contain the child representation
        assertThat(result, containsString("CompositeNode(" + child.toString() + ")"));
        // And it must contain the next node's string representation (produced by printNext())
        assertThat(result, containsString(next.toString()));
    }

    @Test
    public void testEqualsConsidersKeywordValue() {
        // The keyword is stored in the superclass (SimpleKeywordNode) as the value.
        CompositeNode a = new CompositeNode("kw1");
        CompositeNode b = new CompositeNode("kw2");
        assertFalse("Different keyword values must make CompositeNode objects unequal", a.equals(b));
    }
}
