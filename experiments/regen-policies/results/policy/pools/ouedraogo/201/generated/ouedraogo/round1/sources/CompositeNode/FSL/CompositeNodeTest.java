package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link CompositeNode}.
 *
 * The tests cover:
 * <ul>
 *   <li>Getter and setter for the child node.</li>
 *   <li>Equality logic (including null‑child, non‑null child, different types, and different child values).</li>
 *   <li>Hash‑code consistency with {@link #equals(Object)}.</li>
 *   <li>String representation for both the presence and absence of a child node.</li>
 *   <li>Interaction with the {@code next} pointer inherited from {@link Node}.</li>
 * </ul>
 *
 * Only the public API shown in the problem statement is used – no mocking or subclassing of library
 * types is performed.
 */
public class CompositeNodeTest {

    /**
     * Helper method to create a simple {@link SimpleKeywordNode} that can be used as a child or next node.
     *
     * @param type  an arbitrary type identifier (the concrete value is irrelevant for the tests)
     * @param value the value to store in the node
     * @return a new {@link SimpleKeywordNode}
     */
    private SimpleKeywordNode createSimpleNode(int type, String value) {
        SimpleKeywordNode node = new SimpleKeywordNode(type, value);
        // Ensure a deterministic formatInfo so that {@code equals} does not depend on defaults.
        node.setFormatInfo(new FormatInfo(0, 0, false));
        return node;
    }

    @Test
    public void testGetSetChildNode() {
        CompositeNode composite = new CompositeNode("keyword");
        assertNull("Initially the child node must be null", composite.getChildNode());

        SimpleKeywordNode child = createSimpleNode(1, "child");
        composite.setChildNode(child);
        assertSame("Getter must return the exact instance set via setter", child, composite.getChildNode());

        // Replace the child and verify the change is reflected.
        SimpleKeywordNode newChild = createSimpleNode(2, "newChild");
        composite.setChildNode(newChild);
        assertSame("Getter must return the new child after replacement", newChild, composite.getChildNode());
    }

    @Test
    public void testEquals_SameInstance() {
        CompositeNode cn = new CompositeNode("kw");
        assertTrue("An object must be equal to itself", cn.equals(cn));
    }

    @Test
    public void testEquals_NullAndDifferentClass() {
        CompositeNode cn = new CompositeNode("kw");
        assertFalse("CompositeNode must not be equal to null", cn.equals(null));
        assertFalse("CompositeNode must not be equal to an unrelated type", cn.equals("some string"));
    }

    @Test
    public void testEquals_BothChildrenNull() {
        CompositeNode cn1 = new CompositeNode("kw");
        CompositeNode cn2 = new CompositeNode("kw");
        // No child nodes set – both are null.
        assertTrue("Both instances have null child nodes and same keyword, should be equal", cn1.equals(cn2));
        assertEquals("Hash codes must be equal when objects are equal", cn1.hashCode(), cn2.hashCode());
    }

    @Test
    public void testEquals_OneChildNull() {
        CompositeNode cnWithChild = new CompositeNode("kw");
        cnWithChild.setChildNode(createSimpleNode(1, "c"));
        CompositeNode cnWithoutChild = new CompositeNode("kw");

        assertFalse("Instances differ by presence of child node, should not be equal", cnWithChild.equals(cnWithoutChild));
        assertFalse("Symmetric check", cnWithoutChild.equals(cnWithChild));
    }

    @Test
    public void testEquals_BothChildrenNonNullEqual() {
        CompositeNode cn1 = new CompositeNode("kw");
        CompositeNode cn2 = new CompositeNode("kw");

        SimpleKeywordNode child1 = createSimpleNode(1, "child");
        SimpleKeywordNode child2 = createSimpleNode(1, "child"); // separate instance but equal

        cn1.setChildNode(child1);
        cn2.setChildNode(child2);

        assertTrue("Both have equal child nodes and same keyword", cn1.equals(cn2));
        assertEquals("Hash codes must match for equal objects", cn1.hashCode(), cn2.hashCode());
    }

    @Test
    public void testEquals_BothChildrenNonNullNotEqual() {
        CompositeNode cn1 = new CompositeNode("kw");
        CompositeNode cn2 = new CompositeNode("kw");

        cn1.setChildNode(createSimpleNode(1, "childA"));
        cn2.setChildNode(createSimpleNode(2, "childB"));

        assertFalse("Different child node values make the composites unequal", cn1.equals(cn2));
    }

    @Test
    public void testEquals_DifferentKeyword() {
        CompositeNode cn1 = new CompositeNode("kw1");
        CompositeNode cn2 = new CompositeNode("kw2");
        // No child nodes – equality now depends on the keyword stored in the superclass.
        assertFalse("Different keywords must lead to inequality", cn1.equals(cn2));
    }

    @Test
    public void testEquals_WithNextNodeInfluence() {
        // The super.equals implementation also checks the 'next' field.
        CompositeNode cn1 = new CompositeNode("kw");
        CompositeNode cn2 = new CompositeNode("kw");

        // Both have identical child nodes.
        SimpleKeywordNode child = createSimpleNode(1, "child");
        cn1.setChildNode(child);
        cn2.setChildNode(createSimpleNode(1, "child"));

        // Attach identical 'next' nodes.
        SimpleKeywordNode next1 = createSimpleNode(99, "next");
        SimpleKeywordNode next2 = createSimpleNode(99, "next");
        cn1.setNext(next1);
        cn2.setNext(next2);

        assertTrue("When child and next nodes are equal, composites must be equal", cn1.equals(cn2));

        // Change only the next node of cn2.
        SimpleKeywordNode differentNext = createSimpleNode(100, "different");
        cn2.setNext(differentNext);
        assertFalse("Different 'next' nodes break equality", cn1.equals(cn2));
    }

    @Test
    public void testToString_NoChild() {
        CompositeNode cn = new CompositeNode("kw");
        // No child node, no next node.
        String result = cn.toString();
        assertThat("String must indicate lack of child", result, Matchers.startsWith("CompositeNode(no child)"));
        // printNext() from Node returns an empty string when next is null, so the result should be exactly that prefix.
        assertEquals("CompositeNode(no child)", result);
    }

    @Test
    public void testToString_WithChildAndNext() {
        CompositeNode cn = new CompositeNode("kw");
        SimpleKeywordNode child = createSimpleNode(1, "child");
        cn.setChildNode(child);

        // Set a next node to verify that printNext() contribution is appended.
        SimpleKeywordNode next = createSimpleNode(2, "next");
        cn.setNext(next);

        String result = cn.toString();

        // Verify the child part.
        String expectedChildPart = "CompositeNode(" + child.toString() + ")";
        assertThat("Result must contain the child representation", result, Matchers.startsWith(expectedChildPart));

        // Verify that the string of the next node is appended (Node's toString is delegated).
        assertThat("Result must end with the next node's string representation", result, Matchers.endsWith(next.toString()));
    }

    @Test
    public void testHashCode_Consistency() {
        CompositeNode cn1 = new CompositeNode("kw");
        CompositeNode cn2 = new CompositeNode("kw");

        // Both without child nodes.
        assertEquals("Hash codes must be equal for equal objects (no child)", cn1.hashCode(), cn2.hashCode());

        // Add equal child nodes.
        SimpleKeywordNode child1 = createSimpleNode(1, "c");
        SimpleKeywordNode child2 = createSimpleNode(1, "c");
        cn1.setChildNode(child1);
        cn2.setChildNode(child2);

        assertEquals("Hash codes must stay equal after adding equal child nodes", cn1.hashCode(), cn2.hashCode());

        // Change child of one instance.
        cn2.setChildNode(createSimpleNode(2, "different"));
        assertNotEquals("Hash codes should diverge when objects become unequal", cn1.hashCode(), cn2.hashCode());
    }
}
