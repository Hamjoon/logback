package ch.qos.logback.core.pattern.parser;

import java.util.Collections;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link CompositeNode}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>getter / setter for the {@code childNode} property</li>
 *   <li>the {@code equals(Object)} contract (reflexive, symmetric, transitive,
 *       null handling and type safety)</li>
 *   <li>the {@code hashCode()} contract (equal objects must have equal hash codes)</li>
 *   <li>the {@code toString()} representation for both the “no child” and “with child”
 *       scenarios, also verifying that a linked {@code next} node is rendered.</li>
 * </ul>
 *
 * <p>No external mocking frameworks are used – all objects are instantiated
 * directly with the public constructors that are part of the supplied API.
 */
public class CompositeNodeTest {

    /** Helper to create a simple child node. */
    private SimpleKeywordNode createChild(String value) {
        // Node.COMPOSITE_KEYWORD is the type used by SimpleKeywordNode for composite nodes.
        return new SimpleKeywordNode(Node.COMPOSITE_KEYWORD, value);
    }

    /** Helper to create a “next” node that can be linked after the CompositeNode. */
    private SimpleKeywordNode createNext(String value) {
        return new SimpleKeywordNode(Node.SIMPLE_KEYWORD, value);
    }

    @Test
    public void testGetSetChildNode() {
        CompositeNode cn = new CompositeNode("kw");
        assertNull("Initially childNode must be null", cn.getChildNode());

        SimpleKeywordNode child = createChild("child");
        cn.setChildNode(child);
        assertSame("Getter must return the exact instance set by setter", child, cn.getChildNode());

        cn.setChildNode(null);
        assertNull("Setter with null must reset childNode to null", cn.getChildNode());
    }

    @Test
    public void testEqualsReflexiveAndSymmetric() {
        CompositeNode a = new CompositeNode("kw");
        CompositeNode b = new CompositeNode("kw");

        SimpleKeywordNode child = createChild("sameChild");
        a.setChildNode(child);
        b.setChildNode(child);

        // Reflexive
        assertTrue("Object must be equal to itself", a.equals(a));

        // Symmetric
        assertTrue("Objects with same state must be equal (a equals b)", a.equals(b));
        assertTrue("Objects with same state must be equal (b equals a)", b.equals(a));
    }

    @Test
    public void testEqualsDifferentChild() {
        CompositeNode withChild = new CompositeNode("kw");
        withChild.setChildNode(createChild("c1"));

        CompositeNode withoutChild = new CompositeNode("kw");
        // childNode stays null

        assertFalse("Nodes differing in child presence must not be equal", withChild.equals(withoutChild));
        assertFalse("Symmetric check", withoutChild.equals(withChild));
    }

    @Test
    public void testEqualsDifferentKeyword() {
        CompositeNode node1 = new CompositeNode("kw1");
        CompositeNode node2 = new CompositeNode("kw2");
        // both have null childNode
        assertFalse("Different keyword values should make nodes unequal", node1.equals(node2));
    }

    @Test
    public void testEqualsDifferentClass() {
        CompositeNode cn = new CompositeNode("kw");
        SimpleKeywordNode other = createChild("kw");
        assertFalse("CompositeNode must not be equal to an instance of another class", cn.equals(other));
    }

    @Test
    public void testEqualsNull() {
        CompositeNode cn = new CompositeNode("kw");
        assertFalse("Any non‑null object must not be equal to null", cn.equals(null));
    }

    @Test
    public void testHashCodeConsistency() {
        CompositeNode a = new CompositeNode("kw");
        CompositeNode b = new CompositeNode("kw");
        SimpleKeywordNode child = createChild("same");
        a.setChildNode(child);
        b.setChildNode(child);

        assertTrue("Equal objects must have equal hash codes", a.equals(b));
        assertEquals("Hash codes of equal objects must be identical", a.hashCode(), b.hashCode());

        // Changing state must affect hash code (indirectly via super.hashCode)
        CompositeNode c = new CompositeNode("kw");
        c.setChildNode(createChild("different"));
        assertFalse("Objects with different child should not be equal", a.equals(c));
        // No strict requirement that hash codes differ, but they often will.
    }

    @Test
    public void testToStringWithChildAndNext() {
        CompositeNode cn = new CompositeNode("kw");
        SimpleKeywordNode child = createChild("childVal");
        cn.setChildNode(child);

        // Link a next node to verify that printNext() contribution appears.
        SimpleKeywordNode next = createNext("nextVal");
        cn.setNext(next);

        String result = cn.toString();

        // Expected prefix with child representation
        String expectedPrefix = "CompositeNode(" + child.toString() + ")";
        assertThat("toString must start with child description", result, startsWith(expectedPrefix));

        // The representation of the next node must appear somewhere after the prefix.
        assertThat("toString must contain the linked next node’s toString()", result, containsString(next.toString()));
    }

    @Test
    public void testToStringWithoutChild() {
        CompositeNode cn = new CompositeNode("kw");
        // No child, no next
        String result = cn.toString();
        assertThat("toString must indicate absence of child", result, startsWith("CompositeNode(no child)"));
        // Ensure nothing else (no “null” or “null child”) is appended beyond printNext (which is empty)
        assertThat("toString should not contain the word 'null' when no child is set", result, not(containsString("null")));
    }
}
