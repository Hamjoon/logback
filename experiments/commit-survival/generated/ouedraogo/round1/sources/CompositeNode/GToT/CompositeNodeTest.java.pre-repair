package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CompositeNodeTest {

    /* ---------------------------------------------------------------------- */
    /*  List of public methods in CompositeNode (including inherited ones)   */
    /* ---------------------------------------------------------------------- */
    // public Node getChildNode()
    // public void setChildNode(Node childNode)
    // public boolean equals(Object o)
    // public int hashCode()
    // public String toString()
    // (Inherited from Node/FormattingNode are not re‑implemented here)

    /* ---------------------------------------------------------------------- */
    /*  Helper factory methods                                               */
    /* ---------------------------------------------------------------------- */
    private SimpleKeywordNode createSimpleNode(String keyword) {
        // SimpleKeywordNode constructor is protected, but the test class is in the same package,
        // so we can invoke it directly.
        return new SimpleKeywordNode(Node.COMPOSITE_KEYWORD, keyword);
    }

    private CompositeNode createComposite(String keyword) {
        return new CompositeNode(keyword);
    }

    /* ---------------------------------------------------------------------- */
    /*  Basic functionality tests                                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetSetChildNode_Basic() {
        CompositeNode cn = createComposite("parent");
        // initially there is no child
        assertNull("Child should be null initially", cn.getChildNode());

        // set a child and retrieve it
        SimpleKeywordNode child = createSimpleNode("child");
        cn.setChildNode(child);
        assertSame("Getter should return the same instance that was set", child, cn.getChildNode());

        // reset to null
        cn.setChildNode(null);
        assertNull("Child should be null after resetting", cn.getChildNode());
    }

    @Test
    public void testEquals_SameInstance() {
        CompositeNode cn = createComposite("kw");
        assertTrue("An object must be equal to itself", cn.equals(cn));
    }

    @Test
    public void testEquals_Null() {
        CompositeNode cn = createComposite("kw");
        assertFalse("CompositeNode must not be equal to null", cn.equals(null));
    }

    @Test
    public void testEquals_DifferentClass() {
        CompositeNode cn = createComposite("kw");
        Object other = new Object();
        assertFalse("CompositeNode must not be equal to an object of another class", cn.equals(other));
    }

    @Test
    public void testEquals_DifferentKeyword() {
        CompositeNode cn1 = createComposite("kw1");
        CompositeNode cn2 = createComposite("kw2");
        assertFalse("Different keywords should make CompositeNode unequal", cn1.equals(cn2));
    }

    @Test
    public void testEquals_BothChildrenNull() {
        CompositeNode cn1 = createComposite("kw");
        CompositeNode cn2 = createComposite("kw");
        // both have null childNode
        assertTrue("Both objects have null childNode and same keyword", cn1.equals(cn2));
    }

    @Test
    public void testEquals_OneChildNull() {
        CompositeNode cn1 = createComposite("kw");
        CompositeNode cn2 = createComposite("kw");
        cn2.setChildNode(createSimpleNode("child"));
        assertFalse("One object has a child while the other does not", cn1.equals(cn2));
    }

    @Test
    public void testEquals_BothChildrenNonNullEqual() {
        CompositeNode cn1 = createComposite("kw");
        CompositeNode cn2 = createComposite("kw");
        SimpleKeywordNode child1 = createSimpleNode("child");
        SimpleKeywordNode child2 = createSimpleNode("child");
        cn1.setChildNode(child1);
        cn2.setChildNode(child2);
        assertTrue("Both have equal child nodes and same keyword", cn1.equals(cn2));
    }

    @Test
    public void testEquals_BothChildrenNonNullNotEqual() {
        CompositeNode cn1 = createComposite("kw");
        CompositeNode cn2 = createComposite("kw");
        cn1.setChildNode(createSimpleNode("child1"));
        cn2.setChildNode(createSimpleNode("child2"));
        assertFalse("Children differ, so CompositeNode objects must not be equal", cn1.equals(cn2));
    }

    @Test
    public void testHashCode_ConsistencyWithEquals() {
        CompositeNode cn1 = createComposite("kw");
        CompositeNode cn2 = createComposite("kw");
        cn1.setChildNode(createSimpleNode("child"));
        cn2.setChildNode(createSimpleNode("child"));
        assertTrue("Objects that are equal must have same hashCode", cn1.equals(cn2));
        assertEquals("Hash codes must be identical for equal objects", cn1.hashCode(), cn2.hashCode());
    }

    @Test
    public void testToString_WithChild() {
        CompositeNode cn = createComposite("kw");
        SimpleKeywordNode child = createSimpleNode("child");
        cn.setChildNode(child);
        // Ensure next node is null so printNext() contributes nothing
        cn.setNext(null);
        String result = cn.toString();

        // The exact format of child.toString() is not part of the contract, therefore we check
        // that the result contains the expected fragments.
        assertThat(result, startsWith("CompositeNode("));
        assertThat(result, containsString(child.toString()));
        assertThat(result, endsWith(")"));
    }

    @Test
    public void testToString_NoChild() {
        CompositeNode cn = createComposite("kw");
        cn.setNext(null);
        String result = cn.toString();

        assertEquals("CompositeNode(no child)", result);
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge‑case / exceptional scenario tests                              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSetChildNode_NullAfterNonNull() {
        CompositeNode cn = createComposite("kw");
        SimpleKeywordNode child = createSimpleNode("child");
        cn.setChildNode(child);
        assertNotNull("Child should be set", cn.getChildNode());

        // Now set to null – this is a legal operation and must not throw.
        cn.setChildNode(null);
        assertNull("Child must be null after resetting to null", cn.getChildNode());
    }

    @Test
    public void testEquals_SelfWithDifferentNextNode() {
        // The equals implementation in CompositeNode does NOT consider the 'next' field
        // (it delegates to super.equals which also ignores 'next'). Verify that changing
        // the linked‑list next reference does not affect equality.
        CompositeNode cn1 = createComposite("kw");
        CompositeNode cn2 = createComposite("kw");

        Node dummyNext = createSimpleNode("next");
        cn1.setNext(dummyNext);
        // cn2 keeps next == null
        assertTrue("Equality should ignore the 'next' field", cn1.equals(cn2));
    }

    @Test
    public void testEquals_SuperEqualsFails() {
        // Force super.equals to fail by using a different type value.
        // This is achieved by constructing a SimpleKeywordNode directly (type differs).
        SimpleKeywordNode notComposite = new SimpleKeywordNode(Node.SIMPLE_KEYWORD, "kw");
        // Cast to Node to pass the method signature.
        assertFalse("CompositeNode should not be equal to a SimpleKeywordNode with different type",
                new CompositeNode("kw").equals(notComposite));
    }
}
