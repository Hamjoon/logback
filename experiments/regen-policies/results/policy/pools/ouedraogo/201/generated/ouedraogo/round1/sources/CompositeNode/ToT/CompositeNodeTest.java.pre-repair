package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompositeNodeTest {

    /**
     * Helper to create a SimpleKeywordNode that can be used as a child.
     */
    private SimpleKeywordNode createSimpleKeywordNode(String keyword) {
        // SimpleKeywordNode constructor is protected, but this test class is in the same package,
        // therefore we can access it directly.
        return new SimpleKeywordNode(Node.SIMPLE_KEYWORD, keyword);
    }

    @Test
    public void testConstructionAndBasicAccessors() {
        CompositeNode cn = new CompositeNode("parentKeyword");
        // initially childNode should be null
        assertNull("Child node must be null after construction", cn.getChildNode());

        // set a child and verify getter
        SimpleKeywordNode child = createSimpleKeywordNode("childKeyword");
        cn.setChildNode(child);
        assertSame("Getter must return the same instance that was set", child, cn.getChildNode());
    }

    @Test
    public void testEquals_SameObject() {
        CompositeNode cn = new CompositeNode("kw");
        assertTrue("Object must be equal to itself", cn.equals(cn));
    }

    @Test
    public void testEquals_DifferentClass() {
        CompositeNode cn = new CompositeNode("kw");
        Node other = new Node(); // plain Node, different class
        assertFalse("CompositeNode must not be equal to an instance of a different class", cn.equals(other));
    }

    @Test
    public void testEquals_Null() {
        CompositeNode cn = new CompositeNode("kw");
        assertFalse("CompositeNode must not be equal to null", cn.equals(null));
    }

    @Test
    public void testEquals_WithSameChild() {
        CompositeNode cn1 = new CompositeNode("kw");
        CompositeNode cn2 = new CompositeNode("kw");

        SimpleKeywordNode child = createSimpleKeywordNode("child");
        cn1.setChildNode(child);
        cn2.setChildNode(child); // same child instance

        assertTrue("CompositeNodes with same keyword and same child instance must be equal", cn1.equals(cn2));
    }

    @Test
    public void testEquals_WithEqualButDifferentChildInstances() {
        CompositeNode cn1 = new CompositeNode("kw");
        CompositeNode cn2 = new CompositeNode("kw");

        SimpleKeywordNode child1 = createSimpleKeywordNode("child");
        SimpleKeywordNode child2 = createSimpleKeywordNode("child"); // equal according to SimpleKeywordNode.equals

        cn1.setChildNode(child1);
        cn2.setChildNode(child2);

        assertTrue("CompositeNodes with equal (but not identical) child nodes must be equal", cn1.equals(cn2));
    }

    @Test
    public void testEquals_DifferentChild() {
        CompositeNode cn1 = new CompositeNode("kw");
        CompositeNode cn2 = new CompositeNode("kw");

        SimpleKeywordNode child1 = createSimpleKeywordNode("child1");
        SimpleKeywordNode child2 = createSimpleKeywordNode("child2");

        cn1.setChildNode(child1);
        cn2.setChildNode(child2);

        assertFalse("CompositeNodes with different child nodes must not be equal", cn1.equals(cn2));
    }

    @Test
    public void testEquals_OneChildNullOtherNot() {
        CompositeNode cn1 = new CompositeNode("kw");
        CompositeNode cn2 = new CompositeNode("kw");

        SimpleKeywordNode child = createSimpleKeywordNode("child");
        cn1.setChildNode(child);
        // cn2 keeps childNode null

        assertFalse("CompositeNode with child vs without child must not be equal", cn1.equals(cn2));
    }

    @Test
    public void testEquals_DifferentKeyword() {
        CompositeNode cn1 = new CompositeNode("kw1");
        CompositeNode cn2 = new CompositeNode("kw2");
        // both have null child
        assertFalse("CompositeNodes with different keywords must not be equal", cn1.equals(cn2));
    }

    @Test
    public void testHashCode_ConsistencyWithEquals() {
        CompositeNode cn1 = new CompositeNode("kw");
        CompositeNode cn2 = new CompositeNode("kw");

        SimpleKeywordNode child = createSimpleKeywordNode("child");
        cn1.setChildNode(child);
        cn2.setChildNode(child);

        assertTrue("Equal objects must have equal hashCodes", cn1.equals(cn2));
        assertEquals("HashCodes must be equal for equal objects", cn1.hashCode(), cn2.hashCode());
    }

    @Test
    public void testHashCode_DelegatesToSuper() {
        CompositeNode cn = new CompositeNode("kw");
        // hashCode should be exactly the same as the super implementation (SimpleKeywordNode)
        int superHash = ((SimpleKeywordNode) cn).hashCode(); // cast for clarity, same object
        assertEquals("CompositeNode.hashCode must delegate to super.hashCode", superHash, cn.hashCode());
    }

    @Test
    public void testToString_WithChildAndNext() {
        CompositeNode cn = new CompositeNode("parent");
        SimpleKeywordNode child = createSimpleKeywordNode("child");
        cn.setChildNode(child);

        // create a next node to verify that printNext() contribution appears
        SimpleKeywordNode next = createSimpleKeywordNode("next");
        cn.setNext(next);

        String result = cn.toString();

        // Expected pattern: CompositeNode(childNodeString) + nextNodeString
        assertTrue("toString must contain representation of the child node",
                result.contains("CompositeNode(" + child.toString() + ")"));
        assertTrue("toString must contain representation of the next node (via printNext)",
                result.contains(next.toString()));
    }

    @Test
    public void testToString_NoChild() {
        CompositeNode cn = new CompositeNode("parent");
        String result = cn.toString();

        assertTrue("toString must indicate lack of child when childNode is null",
                result.startsWith("CompositeNode(no child)"));
    }
}
