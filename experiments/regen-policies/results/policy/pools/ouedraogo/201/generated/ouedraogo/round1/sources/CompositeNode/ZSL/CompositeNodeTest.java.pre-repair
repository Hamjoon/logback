package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.CompositeNode;
import ch.qos.logback.core.pattern.parser.SimpleKeywordNode;
import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;

import static org.junit.Assert.*;

public class CompositeNodeTest {

    /**
     * Helper to create a SimpleKeywordNode that can be used as a child or next node.
     * The constructor is protected, but the test class resides in the same package,
     * therefore it can be accessed directly.
     */
    private SimpleKeywordNode createSimpleNode(int type, String value) {
        return new SimpleKeywordNode(type, value);
    }

    @Test
    public void testGetSetChildNode() {
        CompositeNode composite = new CompositeNode("keyword");
        assertNull("Initially childNode must be null", composite.getChildNode());

        SimpleKeywordNode child = createSimpleNode(1, "childValue");
        composite.setChildNode(child);
        assertSame("Child node should be the one we set", child, composite.getChildNode());

        // reset to null
        composite.setChildNode(null);
        assertNull("Child node should be null after resetting", composite.getChildNode());
    }

    @Test
    public void testEquals_SameKeyword_NoChild() {
        CompositeNode n1 = new CompositeNode("kw");
        CompositeNode n2 = new CompositeNode("kw");

        // both have no child -> should be equal
        assertTrue("CompositeNodes with same keyword and no child must be equal", n1.equals(n2));
        assertTrue("Symmetric equality", n2.equals(n1));
    }

    @Test
    public void testEquals_DifferentKeyword() {
        CompositeNode n1 = new CompositeNode("kw1");
        CompositeNode n2 = new CompositeNode("kw2");

        assertFalse("Different keywords should make CompositeNodes unequal", n1.equals(n2));
    }

    @Test
    public void testEquals_WithChild() {
        CompositeNode n1 = new CompositeNode("kw");
        CompositeNode n2 = new CompositeNode("kw");

        SimpleKeywordNode child1 = createSimpleNode(2, "value1");
        SimpleKeywordNode child2 = createSimpleNode(2, "value1"); // equal to child1

        n1.setChildNode(child1);
        n2.setChildNode(child2);

        assertTrue("CompositeNodes with equal child nodes must be equal", n1.equals(n2));
        assertTrue("Symmetric equality with child nodes", n2.equals(n1));
    }

    @Test
    public void testEquals_WithDifferentChild() {
        CompositeNode n1 = new CompositeNode("kw");
        CompositeNode n2 = new CompositeNode("kw");

        SimpleKeywordNode child1 = createSimpleNode(2, "value1");
        SimpleKeywordNode child2 = createSimpleNode(2, "value2"); // different value

        n1.setChildNode(child1);
        n2.setChildNode(child2);

        assertFalse("CompositeNodes with different child nodes must not be equal", n1.equals(n2));
    }

    @Test
    public void testEquals_NullAndNonNullChild() {
        CompositeNode n1 = new CompositeNode("kw");
        CompositeNode n2 = new CompositeNode("kw");

        SimpleKeywordNode child = createSimpleNode(3, "c");

        n1.setChildNode(child);
        // n2 keeps null child

        assertFalse("One node with child, the other without, must not be equal", n1.equals(n2));
    }

    @Test
    public void testEquals_WithOtherObjectTypes() {
        CompositeNode composite = new CompositeNode("kw");
        SimpleKeywordNode other = createSimpleNode(1, "kw"); // same value but different class

        assertFalse("CompositeNode must not be equal to an object of another class", composite.equals(other));
    }

    @Test
    public void testHashCode_ConsistencyWithEquals() {
        CompositeNode n1 = new CompositeNode("hashTest");
        CompositeNode n2 = new CompositeNode("hashTest");

        // both have no child – they are equal, hash codes must match
        assertEquals("Hash codes must be equal for equal objects", n1.hashCode(), n2.hashCode());

        SimpleKeywordNode child = createSimpleNode(4, "c");
        n1.setChildNode(child);
        n2.setChildNode(createSimpleNode(4, "c"));

        // still equal, hash codes must match
        assertTrue(n1.equals(n2));
        assertEquals("Hash codes must stay equal after adding equal child nodes", n1.hashCode(), n2.hashCode());
    }

    @Test
    public void testToString_NoChild_NoNext() {
        CompositeNode node = new CompositeNode("kw");
        String str = node.toString();

        assertTrue("String representation must contain 'CompositeNode(no child)' when child is null",
                str.contains("CompositeNode(no child)"));
        // No next node set – nothing else should follow
        assertEquals("CompositeNode(no child)", str);
    }

    @Test
    public void testToString_WithChild_NoNext() {
        CompositeNode node = new CompositeNode("kw");
        SimpleKeywordNode child = createSimpleNode(5, "childVal");
        node.setChildNode(child);

        String str = node.toString();

        assertTrue("String must contain the child node's toString when child is present",
                str.contains("CompositeNode(" + child.toString() + ")"));
        // No next node, so string should end with the child representation
        assertEquals("CompositeNode(" + child.toString() + ")", str);
    }

    @Test
    public void testToString_WithChild_AndNext() {
        CompositeNode node = new CompositeNode("kw");
        SimpleKeywordNode child = createSimpleNode(6, "c");
        node.setChildNode(child);

        SimpleKeywordNode next = createSimpleNode(7, "next");
        node.setNext(next);

        String str = node.toString();

        // Verify that both parts appear in order
        String expectedPrefix = "CompositeNode(" + child.toString() + ")";
        assertTrue("toString must start with composite representation", str.startsWith(expectedPrefix));
        assertTrue("toString must contain the next node's string representation", str.contains(next.toString()));
    }
}
