package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;

/**
 * Unit tests for {@link CompositeNode}.
 *
 * The tests cover:
 * <ul>
 *   <li>construction and basic getters/setters</li>
 *   <li>the {@code equals} contract (including null child, same child, different child,
 *       different keyword and different class)</li>
 *   <li>hashCode consistency with equals</li>
 *   <li>the {@code toString} representation for nodes with and without a child</li>
 * </ul>
 */
public class CompositeNodeTest {

    /**
     * Helper that creates a simple {@link SimpleKeywordNode} that can be used as a child.
     */
    private SimpleKeywordNode createSimpleNode(String keyword) {
        // SimpleKeywordNode has a protected constructor; we can instantiate it directly
        // because it is public in the test classpath.
        return new SimpleKeywordNode(Node.SIMPLE_KEYWORD, keyword);
    }

    @Test
    public void testConstructorAndChildAccessors() {
        CompositeNode cn = new CompositeNode("testKeyword");

        // Initially there is no child
        assertNull("Child node should be null after construction", cn.getChildNode());

        // Set a child and verify getter
        SimpleKeywordNode child = createSimpleNode("child");
        cn.setChildNode(child);
        assertSame("Getter should return the same instance that was set", child, cn.getChildNode());
    }

    @Test
    public void testEqualsWithBothChildrenNull() {
        CompositeNode cn1 = new CompositeNode("sameKeyword");
        CompositeNode cn2 = new CompositeNode("sameKeyword");

        // Both have null child nodes
        assertTrue("CompositeNodes with same keyword and null child should be equal", cn1.equals(cn2));
        assertTrue("Symmetric equality", cn2.equals(cn1));

        // hashCode must be identical because equals is true and hashCode delegates to super
        assertEquals("hashCode must be equal for equal objects", cn1.hashCode(), cn2.hashCode());
    }

    @Test
    public void testEqualsWithIdenticalChild() {
        SimpleKeywordNode child = createSimpleNode("childKeyword");

        CompositeNode cn1 = new CompositeNode("kw");
        CompositeNode cn2 = new CompositeNode("kw");

        cn1.setChildNode(child);
        cn2.setChildNode(child); // same instance

        assertTrue("CompositeNodes with identical child instances should be equal", cn1.equals(cn2));
        assertEquals("hashCode must be equal for equal objects", cn1.hashCode(), cn2.hashCode());

        // toString should contain the child's toString representation
        String expectedFragment = "CompositeNode(" + child.toString() + ")";
        assertTrue("toString must contain child representation", cn1.toString().contains(child.toString()));
        assertTrue("toString must start with expected fragment", cn1.toString().startsWith(expectedFragment));
    }

    @Test
    public void testEqualsWithDifferentChildInstances() {
        SimpleKeywordNode child1 = createSimpleNode("child1");
        SimpleKeywordNode child2 = createSimpleNode("child2");

        CompositeNode cn1 = new CompositeNode("kw");
        CompositeNode cn2 = new CompositeNode("kw");

        cn1.setChildNode(child1);
        cn2.setChildNode(child2);

        assertFalse("CompositeNodes with different child nodes must not be equal", cn1.equals(cn2));
    }

    @Test
    public void testEqualsDifferentKeyword() {
        CompositeNode cn1 = new CompositeNode("kw1");
        CompositeNode cn2 = new CompositeNode("kw2");

        // No child nodes – equality depends on super.equals which checks the keyword/value
        assertFalse("CompositeNodes with different keyword values must not be equal", cn1.equals(cn2));
    }

    @Test
    public void testEqualsDifferentClass() {
        CompositeNode cn = new CompositeNode("kw");
        SimpleKeywordNode other = createSimpleNode("kw");

        assertFalse("CompositeNode must not be equal to an instance of another class", cn.equals(other));
    }

    @Test
    public void testToStringWithoutChild() {
        CompositeNode cn = new CompositeNode("kw");
        String s = cn.toString();

        // Expected format when there is no child: "CompositeNode(no child)"
        assertTrue("toString should contain 'CompositeNode(no child)' when child is null", s.contains("CompositeNode(no child)"));
        // No extra brackets should appear
        assertFalse("toString should not contain '(' when there is no child", s.contains("("));
    }

    @Test
    public void testToStringWithChild() {
        SimpleKeywordNode child = createSimpleNode("c");
        CompositeNode cn = new CompositeNode("kw");
        cn.setChildNode(child);

        String s = cn.toString();

        // The representation must embed the child's toString inside parentheses
        String expectedPrefix = "CompositeNode(" + child.toString() + ")";
        assertTrue("toString should start with the child representation", s.startsWith(expectedPrefix));
    }

    @Test
    public void testHashCodeConsistencyWhenChildChanges() {
        CompositeNode cn = new CompositeNode("kw");
        int hashBefore = cn.hashCode();

        // Changing the child does NOT affect hashCode (as per implementation)
        cn.setChildNode(createSimpleNode("newChild"));
        int hashAfter = cn.hashCode();

        assertEquals("hashCode should remain the same regardless of child node (delegates to super)", hashBefore, hashAfter);
    }
}
