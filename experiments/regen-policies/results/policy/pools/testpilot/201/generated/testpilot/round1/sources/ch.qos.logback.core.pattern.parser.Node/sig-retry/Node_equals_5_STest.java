package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Fixed test for {@link Node#equals(Object)}.
 *
 * The original test used a non‑existent {@code addChild(Node)} method.
 * In the current Logback version the {@code children} list is a private
 * field without a public mutator.  To keep the test semantics we add
 * children via reflection.
 */
public class Node_equals_5_STest {

    /**
     * Helper that injects a child node into the private {@code children}
     * list of a {@link Node} instance using reflection.
     *
     * @param parent the node that should receive the child
     * @param child  the child node to add
     */
    private void addChildReflectively(Node parent, Node child) {
        try {
            Field childrenField = Node.class.getDeclaredField("children");
            childrenField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<Node> children = (List<Node>) childrenField.get(parent);
            children.add(child);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to add child reflectively", e);
        }
    }

    @Test
    public void testEquals() {
        // basic reflexive check
        Node n1 = new Node(1, "foo");
        assertTrue("Node should be equal to itself", n1.equals(n1));

        // equal nodes with same type and token, no children
        Node n2 = new Node(1, "foo");
        assertTrue("Nodes with same type and token should be equal", n1.equals(n2));
        assertTrue("Equality should be symmetric", n2.equals(n1));

        // comparison with null
        assertFalse("Node should not be equal to null", n1.equals(null));

        // different type
        Node nDiffType = new Node(2, "foo");
        assertFalse("Nodes with different type should not be equal", n1.equals(nDiffType));

        // different token
        Node nDiffToken = new Node(1, "bar");
        assertFalse("Nodes with different token should not be equal", n1.equals(nDiffToken));

        // same type and token but different children
        Node nWithChild = new Node(1, "foo");
        addChildReflectively(nWithChild, new Node(3, "child"));
        assertFalse("Nodes with different children should not be equal", n1.equals(nWithChild));

        // both have identical children
        Node n1Child = new Node(1, "foo");
        Node child1 = new Node(3, "child");
        addChildReflectively(n1Child, child1);

        Node n2Child = new Node(1, "foo");
        Node child2 = new Node(3, "child");
        addChildReflectively(n2Child, child2);

        assertTrue("Nodes with identical children should be equal", n1Child.equals(n2Child));
        assertTrue("Symmetry with children", n2Child.equals(n1Child));
    }
}
