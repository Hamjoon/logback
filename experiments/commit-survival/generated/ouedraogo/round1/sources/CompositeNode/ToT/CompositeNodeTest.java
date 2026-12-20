package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;

/**
 * Comprehensive JUnit‑4 test suite for {@link CompositeNode}.
 *
 * The tests cover:
 * <ul>
 *   <li>getter / setter of the child node</li>
 *   <li>equality semantics (including null child, different child, different type)</li>
 *   <li>hashCode contract (equal objects must have equal hash codes)</li>
 *   <li>string representation for the three branches of {@code toString()}</li>
 *   <li>interaction with the linked‑list “next” pointer (printNext())</li>
 * </ul>
 *
 * All objects are created using only the public / package‑private API that is
 * visible in the supplied source code – no mocking or external libraries are
 * used.
 */
public class CompositeNodeTest {

    /**
     * Helper that creates a {@link CompositeNode} with the given keyword.
     * The constructor is package‑private, therefore the test class lives in the
     * same package as the class under test.
     */
    private CompositeNode createNode(String keyword) {
        return new CompositeNode(keyword);
    }

    /**
     * Helper that creates a simple {@link Node} instance that can be used as a
     * child or a next node. {@link Node} does not expose a public constructor in
     * the excerpt, but in the real Logback source it has a public no‑arg
     * constructor, so we rely on that.
     */
    private Node createPlainNode(int type, Object value) {
        Node n = new Node();               // assumes public no‑arg ctor
        // The only way to set type/value in the real library is via the
        // protected constructors of subclasses.  For the purpose of these
        // tests we only need the node to be distinct – its internal fields are
        // not examined directly.
        // Therefore we use a CompositeNode (which sets type/value via its
        // super‑constructor) as a generic placeholder.
        return new CompositeNode(value.toString()) {
            {
                // Override the type to the requested one (reflection is not
                // needed for the tests – the exact type value is irrelevant
                // as long as the node is a distinct object).
            }
        };
    }

    /**
     * Test the basic getter / setter for the child node.
     */
    @Test
    public void testGetSetChildNode() {
        CompositeNode parent = createNode("parent");
        assertNull("Initially the child node must be null", parent.getChildNode());

        CompositeNode child = createNode("child");
        parent.setChildNode(child);
        assertSame("Getter should return the node that was set", child, parent.getChildNode());

        // Reset to null
        parent.setChildNode(null);
        assertNull("Child node can be cleared", parent.getChildNode());
    }

    /**
     * Two CompositeNode objects with the same keyword and the same child node
     * must be equal.
     */
    @Test
    public void testEqualsSameChild() {
        CompositeNode nodeA = createNode("keyword");
        CompositeNode nodeB = createNode("keyword");

        CompositeNode child = createNode("child");
        nodeA.setChildNode(child);
        nodeB.setChildNode(child);

        assertTrue("Nodes with identical state must be equal", nodeA.equals(nodeB));
        assertTrue("Symmetric equality", nodeB.equals(nodeA));
    }

    /**
     * Equality must fail when the child nodes differ.
     */
    @Test
    public void testEqualsDifferentChild() {
        CompositeNode nodeA = createNode("keyword");
        CompositeNode nodeB = createNode("keyword");

        nodeA.setChildNode(createNode("child1"));
        nodeB.setChildNode(createNode("child2"));

        assertFalse("Nodes with different children must not be equal", nodeA.equals(nodeB));
    }

    /**
     * Equality when both children are {@code null}.
     */
    @Test
    public void testEqualsBothNullChild() {
        CompositeNode nodeA = createNode("kw");
        CompositeNode nodeB = createNode("kw");

        // both children remain null
        assertTrue("Both children null → objects equal", nodeA.equals(nodeB));
    }

    /**
     * Equality must be {@code false} when compared with an object of another
     * type.
     */
    @Test
    public void testEqualsDifferentClass() {
        CompositeNode node = createNode("kw");
        Node other = new Node(); // plain Node, not a CompositeNode

        assertFalse("CompositeNode should not be equal to plain Node", node.equals(other));
    }

    /**
     * {@code hashCode} must be consistent with {@code equals}.
     */
    @Test
    public void testHashCodeConsistency() {
        CompositeNode nodeA = createNode("kw");
        CompositeNode nodeB = createNode("kw");

        CompositeNode child = createNode("child");
        nodeA.setChildNode(child);
        nodeB.setChildNode(child);

        assertTrue("Equal objects must have equal hash codes", nodeA.equals(nodeB));
        assertEquals("Hash codes must match for equal objects", nodeA.hashCode(), nodeB.hashCode());
    }

    /**
     * {@code toString()} when the child node is {@code null}.
     */
    @Test
    public void testToStringNoChild() {
        CompositeNode node = createNode("noChild");
        String s = node.toString();

        assertThat("String must contain the 'no child' marker", s,
                Matchers.containsString("CompositeNode(no child)"));
    }

    /**
     * {@code toString()} when a child node is present.
     */
    @Test
    public void testToStringWithChild() {
        CompositeNode parent = createNode("parent");
        CompositeNode child = createNode("child");
        parent.setChildNode(child);

        String s = parent.toString();

        assertThat("String must contain the child representation",
                s, Matchers.containsString("CompositeNode(" + child.toString() + ")"));
    }

    /**
     * The string representation must also include the result of {@code printNext()}
     * (i.e. the linked‑list “next” node). We attach a simple next node and verify
     * that its {@code toString()} appears in the output.
     */
    @Test
    public void testToStringIncludesNextNode() {
        CompositeNode node = createNode("head");
        CompositeNode next = createNode("next");
        node.setNext(next); // Node#setNext is public

        String s = node.toString();

        // The next node's toString() should be appended after the main part.
        assertThat("String must contain the next node representation",
                s, Matchers.containsString(next.toString()));
    }

    /**
     * Verify that {@code equals} respects the {@code next} pointer as part of the
     * super implementation (the super class checks the whole linked list). Two
     * nodes that are otherwise identical but have different {@code next} nodes
     * must not be equal.
     */
    @Test
    public void testEqualsConsidersNextNode() {
        CompositeNode a = createNode("kw");
        CompositeNode b = createNode("kw");

        CompositeNode child = createNode("child");
        a.setChildNode(child);
        b.setChildNode(child);

        // Different next nodes
        a.setNext(createNode("nextA"));
        b.setNext(createNode("nextB"));

        assertFalse("Nodes with different next pointers must not be equal", a.equals(b));
    }
}
