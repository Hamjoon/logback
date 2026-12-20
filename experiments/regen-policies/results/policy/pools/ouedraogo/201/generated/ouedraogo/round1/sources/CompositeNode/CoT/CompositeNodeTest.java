package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Collections;

/**
 * Test suite for {@link CompositeNode}.
 *
 * <p>Public methods extracted from {@code CompositeNode}:</p>
 * <ul>
 *   <li>{@code public Node getChildNode()}</li>
 *   <li>{@code public void setChildNode(Node childNode)}</li>
 *   <li>{@code public boolean equals(Object o)}</li>
 *   <li>{@code public int hashCode()}</li>
 *   <li>{@code public String toString()}</li>
 * </ul>
 *
 * The tests below cover normal behaviour, edge cases and contract
 * expectations (equals / hashCode consistency, toString content, etc.).
 */
public class CompositeNodeTest {

    /* --------------------------------------------------------------------- */
    /* Helper methods                                                       */
    /* --------------------------------------------------------------------- */

    /**
     * Creates a {@link CompositeNode} with the given keyword.
     */
    private CompositeNode createComposite(String keyword) {
        // The constructor is package‑private, therefore the test resides in the same package.
        return new CompositeNode(keyword);
    }

    /**
     * Creates a minimal {@link Node} instance.  The concrete {@code Node}
     * class has a public no‑arg constructor (as inferred from the library API),
     * so we can instantiate it directly.
     */
    private Node createSimpleNode() {
        return new Node();
    }

    /* --------------------------------------------------------------------- */
    /* Basic functionality tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetAndSetChildNode_initiallyNull() {
        CompositeNode cn = createComposite("kw");
        assertNull("Child node should be null after construction", cn.getChildNode());

        Node child = createSimpleNode();
        cn.setChildNode(child);
        assertSame("Getter should return the node set via setter", child, cn.getChildNode());
    }

    @Test
    public void testEquals_sameInstance() {
        CompositeNode cn = createComposite("same");
        assertTrue("Object must be equal to itself", cn.equals(cn));
    }

    @Test
    public void testEquals_null() {
        CompositeNode cn = createComposite("kw");
        assertFalse("CompositeNode must not be equal to null", cn.equals(null));
    }

    @Test
    public void testEquals_differentClass() {
        CompositeNode cn = createComposite("kw");
        FormattingNode other = new FormattingNode(); // any other Node subclass
        assertFalse("CompositeNode must not be equal to an object of another class", cn.equals(other));
    }

    @Test
    public void testEquals_differentKeyword() {
        CompositeNode cn1 = createComposite("kw1");
        CompositeNode cn2 = createComposite("kw2");
        assertFalse("CompositeNodes with different keywords must not be equal", cn1.equals(cn2));
    }

    @Test
    public void testEquals_sameKeywordDifferentChild() {
        CompositeNode cn1 = createComposite("kw");
        CompositeNode cn2 = createComposite("kw");

        Node child1 = createSimpleNode();
        Node child2 = createSimpleNode();

        cn1.setChildNode(child1);
        cn2.setChildNode(child2);

        // Since child nodes are different objects, equality should be false.
        assertFalse("CompositeNodes with same keyword but different child nodes must not be equal", cn1.equals(cn2));
    }

    @Test
    public void testEquals_sameKeywordSameChildReference() {
        CompositeNode cn1 = createComposite("kw");
        CompositeNode cn2 = createComposite("kw");

        Node child = createSimpleNode();
        cn1.setChildNode(child);
        cn2.setChildNode(child);

        assertTrue("CompositeNodes with same keyword and same child reference must be equal", cn1.equals(cn2));
        // hashCode contract
        assertEquals("Equal objects must have identical hashCodes", cn1.hashCode(), cn2.hashCode());
    }

    @Test
    public void testEquals_sameKeywordBothChildrenNull() {
        CompositeNode cn1 = createComposite("kw");
        CompositeNode cn2 = createComposite("kw");
        // both children are null by default
        assertTrue("Both children null and same keyword => equal", cn1.equals(cn2));
        assertEquals("HashCodes must match for equal objects", cn1.hashCode(), cn2.hashCode());
    }

    @Test
    public void testToString_noChild() {
        CompositeNode cn = createComposite("kw");
        String s = cn.toString();

        assertThat("toString should contain indication of no child", s, containsString("CompositeNode(no child)"));
        // printNext() returns empty string when there is no next node; we cannot guarantee its exact output,
        // but the string must start with the expected prefix.
        assertThat(s, startsWith("CompositeNode(no child)"));
    }

    @Test
    public void testToString_withChild() {
        CompositeNode cn = createComposite("kw");
        Node child = createSimpleNode();
        cn.setChildNode(child);

        String s = cn.toString();

        String expectedFragment = "CompositeNode(" + child.toString() + ")";
        assertThat("toString should embed the child's toString()", s, containsString(expectedFragment));
        assertThat(s, startsWith(expectedFragment));
    }

    /* --------------------------------------------------------------------- */
    /* Edge‑case / exception handling tests                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetChildNode_nullOverridesExisting() {
        CompositeNode cn = createComposite("kw");
        Node child = createSimpleNode();
        cn.setChildNode(child);
        assertNotNull("Child should be set", cn.getChildNode());

        cn.setChildNode(null);
        assertNull("Child should be cleared when set to null", cn.getChildNode());

        // Equality after clearing child should match another instance with null child
        CompositeNode other = createComposite("kw");
        assertTrue("Both instances have same keyword and null child => equal", cn.equals(other));
    }

    @Test
    public void testEquals_superEqualsFails_dueToDifferentKeyword() {
        // The superclass SimpleKeywordNode stores the keyword as its value.
        // Two CompositeNode objects with different keywords must be unequal even if child nodes are identical.
        CompositeNode cn1 = createComposite("alpha");
        CompositeNode cn2 = createComposite("beta");
        Node sharedChild = createSimpleNode();
        cn1.setChildNode(sharedChild);
        cn2.setChildNode(sharedChild);

        assertFalse("Different keywords cause super.equals() to return false", cn1.equals(cn2));
    }

    @Test
    public void testHashCode_consistencyAcrossMutations() {
        CompositeNode cn = createComposite("hash");
        int hash1 = cn.hashCode();

        // Mutate internal state (add a child)
        cn.setChildNode(createSimpleNode());
        int hash2 = cn.hashCode();

        // hashCode is delegated to super (which depends on type/value, not on childNode),
        // therefore hash should stay the same.
        assertEquals("hashCode should remain stable regardless of childNode changes", hash1, hash2);
    }

    @Test
    public void testEqualsWithNextNodeSet() {
        // Verify that the presence of a 'next' node does not affect equality of CompositeNode
        CompositeNode cn1 = createComposite("kw");
        CompositeNode cn2 = createComposite("kw");

        Node child = createSimpleNode();
        cn1.setChildNode(child);
        cn2.setChildNode(child);

        Node next = createSimpleNode();
        cn1.setNext(next);
        cn2.setNext(next);

        assertTrue("CompositeNodes with identical next nodes should still be equal", cn1.equals(cn2));
    }
}
