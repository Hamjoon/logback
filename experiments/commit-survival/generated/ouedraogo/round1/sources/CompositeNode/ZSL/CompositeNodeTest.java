package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.CompositeNode;
import ch.qos.logback.core.pattern.parser.SimpleKeywordNode;
import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;

import static org.junit.Assert.*;

public class CompositeNodeTest {

    /**
     * Helper method to create a simple child node.
     */
    private SimpleKeywordNode createChildNode(String value) {
        // Node.COMPOSITE_KEYWORD is a public static constant defined in Node.
        // The SimpleKeywordNode constructor is protected, but we are in the same package,
        // so we can call it directly.
        return new SimpleKeywordNode(Node.COMPOSITE_KEYWORD, value);
    }

    @Test
    public void testChildNodeGetterSetter() {
        CompositeNode cn = new CompositeNode("parentKeyword");
        // initially no child
        assertNull("Child node should be null initially", cn.getChildNode());

        SimpleKeywordNode child = createChildNode("childKeyword");
        cn.setChildNode(child);
        assertSame("Getter should return the same instance that was set", child, cn.getChildNode());
    }

    @Test
    public void testEqualsReflexive() {
        CompositeNode cn = new CompositeNode("kw");
        assertTrue("CompositeNode must be equal to itself", cn.equals(cn));
    }

    @Test
    public void testEqualsNullAndDifferentClass() {
        CompositeNode cn = new CompositeNode("kw");
        assertFalse("CompositeNode must not be equal to null", cn.equals(null));
        assertFalse("CompositeNode must not be equal to an unrelated object", cn.equals("some string"));
    }

    @Test
    public void testEqualsDifferentKeyword() {
        CompositeNode cn1 = new CompositeNode("kw1");
        CompositeNode cn2 = new CompositeNode("kw2");
        assertFalse("CompositeNodes with different keywords should not be equal", cn1.equals(cn2));
    }

    @Test
    public void testEqualsSameKeywordNoChild() {
        CompositeNode cn1 = new CompositeNode("sameKw");
        CompositeNode cn2 = new CompositeNode("sameKw");
        assertTrue("CompositeNodes with same keyword and no child should be equal", cn1.equals(cn2));
        assertTrue("Equality should be symmetric", cn2.equals(cn1));
    }

    @Test
    public void testEqualsSameKeywordWithEqualChild() {
        CompositeNode cn1 = new CompositeNode("kw");
        CompositeNode cn2 = new CompositeNode("kw");

        SimpleKeywordNode child1 = createChildNode("child");
        SimpleKeywordNode child2 = createChildNode("child"); // same value => equal via super.equals

        cn1.setChildNode(child1);
        cn2.setChildNode(child2);

        assertTrue("CompositeNodes with same keyword and equal children should be equal", cn1.equals(cn2));
        assertTrue("Equality should be symmetric", cn2.equals(cn1));
    }

    @Test
    public void testEqualsSameKeywordWithDifferentChild() {
        CompositeNode cn1 = new CompositeNode("kw");
        CompositeNode cn2 = new CompositeNode("kw");

        SimpleKeywordNode child1 = createChildNode("childA");
        SimpleKeywordNode child2 = createChildNode("childB"); // different value

        cn1.setChildNode(child1);
        cn2.setChildNode(child2);

        assertFalse("CompositeNodes with same keyword but different children must not be equal", cn1.equals(cn2));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        CompositeNode cn1 = new CompositeNode("hashKw");
        CompositeNode cn2 = new CompositeNode("hashKw");
        assertTrue("Objects that are equal must have the same hashCode", cn1.equals(cn2));
        assertEquals("Hash codes must match for equal objects", cn1.hashCode(), cn2.hashCode());

        // with child nodes
        SimpleKeywordNode child = createChildNode("child");
        cn1.setChildNode(child);
        cn2.setChildNode(child);
        assertTrue("Objects that are equal (including child) must have the same hashCode", cn1.equals(cn2));
        assertEquals("Hash codes must match for equal objects with child", cn1.hashCode(), cn2.hashCode());
    }

    @Test
    public void testToStringWithoutChild() {
        CompositeNode cn = new CompositeNode("noChildKw");
        String s = cn.toString();
        assertTrue("toString should contain the no‑child description", s.startsWith("CompositeNode(no child)"));
        // When there is no next node, printNext() should contribute nothing,
        // therefore the string should be exactly the no‑child description.
        assertEquals("CompositeNode(no child)", s);
    }

    @Test
    public void testToStringWithChild() {
        CompositeNode cn = new CompositeNode("withChildKw");
        SimpleKeywordNode child = createChildNode("myChild");
        cn.setChildNode(child);

        String s = cn.toString();
        String expectedPrefix = "CompositeNode(" + child.toString() + ")";
        assertTrue("toString should start with the child representation", s.startsWith(expectedPrefix));
        // No next node set, so the rest of the string should be exactly the prefix.
        assertEquals(expectedPrefix, s);
    }

    @Test
    public void testToStringWithNextNode() {
        CompositeNode cn = new CompositeNode("parent");
        SimpleKeywordNode child = createChildNode("child");
        cn.setChildNode(child);

        // create a next node and attach it
        SimpleKeywordNode next = createChildNode("nextNode");
        cn.setNext(next);

        String s = cn.toString();
        String expectedPrefix = "CompositeNode(" + child.toString() + ")";
        // The string should contain the prefix and then the string representation of the next node
        assertTrue("toString should start with the child representation", s.startsWith(expectedPrefix));
        assertTrue("toString should contain the next node's toString output", s.contains(next.toString()));
    }
}
