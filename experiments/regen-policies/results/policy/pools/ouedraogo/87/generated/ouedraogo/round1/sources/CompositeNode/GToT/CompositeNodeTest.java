package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;

/**
 * Comprehensive JUnit‑4 test suite for {@link CompositeNode}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API extraction</li>
 *   <li>Basic functionality of each method</li>
 *   <li>Edge‑case and exception scenarios (null values, different types, etc.)</li>
 *   <li>Consistency of {@code equals} / {@code hashCode}</li>
 *   <li>String representation via {@code toString}</li>
 * </ul>
 *
 * Only the classes, constructors and methods that appear in the supplied source
 * and its declared dependencies are used – no mocking or external APIs.
 */
public class CompositeNodeTest {

    /** Helper to create a simple child node with a distinct keyword. */
    private SimpleKeywordNode createChild(String keyword) {
        // SimpleKeywordNode constructor: (int type, Object value)
        // The constant Node.COMPOSITE_KEYWORD is not accessible here, but any int works
        // because the type is not used by the tests.
        return new SimpleKeywordNode(0, keyword);
    }

    /** Helper to create a stand‑alone next node (used for printNext() verification). */
    private SimpleKeywordNode createNext(String keyword) {
        return new SimpleKeywordNode(0, keyword);
    }

    // -------------------------------------------------------------------------
    // 1. getChildNode / setChildNode
    // -------------------------------------------------------------------------
    @Test
    public void testSetAndGetChildNode() {
        CompositeNode cn = new CompositeNode("parent");
        assertNull("Initially childNode must be null", cn.getChildNode());

        SimpleKeywordNode child = createChild("child");
        cn.setChildNode(child);
        assertSame("Getter should return the same instance set by setter", child, cn.getChildNode());

        // Reset to null
        cn.setChildNode(null);
        assertNull("After resetting, childNode must be null again", cn.getChildNode());
    }

    // -------------------------------------------------------------------------
    // 2. equals(Object)
    // -------------------------------------------------------------------------
    @Test
    public void testEqualsReflexive() {
        CompositeNode cn = new CompositeNode("kw");
        assertTrue("Object must be equal to itself", cn.equals(cn));
    }

    @Test
    public void testEqualsNull() {
        CompositeNode cn = new CompositeNode("kw");
        assertFalse("CompositeNode must not be equal to null", cn.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        CompositeNode cn = new CompositeNode("kw");
        SimpleKeywordNode other = createChild("kw");
        assertFalse("CompositeNode must not be equal to an instance of another class", cn.equals(other));
    }

    @Test
    public void testEqualsBothChildrenNull() {
        CompositeNode cn1 = new CompositeNode("kw");
        CompositeNode cn2 = new CompositeNode("kw");
        // both have null childNode
        assertTrue("Both having null childNode should be equal", cn1.equals(cn2));
    }

    @Test
    public void testEqualsSameChildInstance() {
        SimpleKeywordNode child = createChild("same");
        CompositeNode cn1 = new CompositeNode("kw");
        CompositeNode cn2 = new CompositeNode("kw");
        cn1.setChildNode(child);
        cn2.setChildNode(child);
        assertTrue("CompositeNodes with the same child instance must be equal", cn1.equals(cn2));
    }

    @Test
    public void testEqualsDifferentChildInstances() {
        CompositeNode cn1 = new CompositeNode("kw");
        CompositeNode cn2 = new CompositeNode("kw");
        cn1.setChildNode(createChild("child1"));
        cn2.setChildNode(createChild("child2"));
        assertFalse("CompositeNodes with different child instances must not be equal", cn1.equals(cn2));
    }

    @Test
    public void testEqualsChildEquality() {
        // Two distinct child nodes that are equal according to their own equals()
        SimpleKeywordNode child1 = createChild("equal");
        SimpleKeywordNode child2 = createChild("equal"); // same keyword, SimpleKeywordNode equals uses super which checks value
        CompositeNode cn1 = new CompositeNode("kw");
        CompositeNode cn2 = new CompositeNode("kw");
        cn1.setChildNode(child1);
        cn2.setChildNode(child2);
        // The underlying SimpleKeywordNode equality should consider the value field,
        // therefore the CompositeNodes should be equal.
        assertTrue("CompositeNodes with equal child objects should be equal", cn1.equals(cn2));
    }

    // -------------------------------------------------------------------------
    // 3. hashCode()
    // -------------------------------------------------------------------------
    @Test
    public void testHashCodeConsistencyWithEquals() {
        CompositeNode cn1 = new CompositeNode("kw");
        CompositeNode cn2 = new CompositeNode("kw");
        // both null child => equal
        assertEquals("Equal objects must have identical hashCodes", cn1.hashCode(), cn2.hashCode());

        SimpleKeywordNode child = createChild("child");
        cn1.setChildNode(child);
        cn2.setChildNode(child);
        assertEquals("Equal objects with same child must have identical hashCodes", cn1.hashCode(), cn2.hashCode());
    }

    // -------------------------------------------------------------------------
    // 4. toString()
    // -------------------------------------------------------------------------
    @Test
    public void testToStringNoChild() {
        CompositeNode cn = new CompositeNode("kw");
        String s = cn.toString();
        assertTrue("toString must contain the no‑child message", s.contains("CompositeNode(no child)"));
        // No next node set, so only the no‑child message should be present
        assertFalse("toString must not contain '(' after no child message", s.contains("("));
    }

    @Test
    public void testToStringWithChild() {
        CompositeNode cn = new CompositeNode("kw");
        SimpleKeywordNode child = createChild("myChild");
        cn.setChildNode(child);
        String s = cn.toString();

        assertTrue("toString must contain the child representation", s.contains("CompositeNode(" + child.toString() + ")"));
        // Ensure the closing parenthesis is present
        assertTrue("toString must close the CompositeNode parenthesis", s.contains(")"));
    }

    @Test
    public void testToStringWithNextNode() {
        CompositeNode cn = new CompositeNode("kw");
        SimpleKeywordNode child = createChild("child");
        cn.setChildNode(child);

        SimpleKeywordNode next = createNext("next");
        cn.setNext(next); // Node#setNext is available

        String s = cn.toString();

        // Verify child part
        assertTrue("toString must contain child representation", s.contains("CompositeNode(" + child.toString() + ")"));
        // Verify that the next node's toString appears after the child part
        assertTrue("toString must contain the next node's string representation", s.contains(next.toString()));
    }

    // -------------------------------------------------------------------------
    // 5. Edge cases for setChildNode(null) after a non‑null child
    // -------------------------------------------------------------------------
    @Test
    public void testSetChildNodeToNullAfterNonNull() {
        CompositeNode cn = new CompositeNode("kw");
        SimpleKeywordNode child = createChild("temp");
        cn.setChildNode(child);
        assertNotNull("Child should be set", cn.getChildNode());

        cn.setChildNode(null);
        assertNull("Child must be null after resetting", cn.getChildNode());

        // toString must now reflect the no‑child state
        assertTrue("toString after clearing child must contain no‑child message",
                cn.toString().contains("CompositeNode(no child)"));
    }

    // -------------------------------------------------------------------------
    // 6. Verify that equals is robust against a subclass instance with same state
    // -------------------------------------------------------------------------
    @Test
    public void testEqualsAgainstSubclassInstance() {
        // Create an anonymous subclass of CompositeNode with the same state
        CompositeNode original = new CompositeNode("kw");
        SimpleKeywordNode child = createChild("child");
        original.setChildNode(child);

        CompositeNode subclass = new CompositeNode("kw") {
            // no extra fields
        };
        subclass.setChildNode(child);

        // The equals implementation checks instanceof CompositeNode, which is true for the subclass,
        // so they should be considered equal.
        assertTrue("CompositeNode should be equal to its subclass instance with same state", original.equals(subclass));
    }
}
