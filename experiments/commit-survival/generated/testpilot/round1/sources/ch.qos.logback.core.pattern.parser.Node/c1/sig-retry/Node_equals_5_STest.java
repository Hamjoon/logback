package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Field;

/**
 * Tests for {@link Node#equals(Object)}.
 *
 * The test creates several {@link Node} instances with identical and different
 * internal state and verifies the contract of {@code equals}.
 *
 * The original test used a non‑existent {@code addChild(Node)} method.
 * To keep the test independent of the concrete {@code Node} implementation
 * we add children via reflection, accessing the private {@code children}
 * field that stores the child list.
 */
public class Node_equals_5_STest {

    /**
     * Adds a child to the given {@code Node} using reflection.
     *
     * @param parent the node to which the child should be added
     * @param child  the child node
     */
    private static void addChild(Node parent, Node child) {
        try {
            // The field name used by the current Logback implementation is "children".
            // If the implementation changes, this reflective access will need to be updated.
            Field childrenField = Node.class.getDeclaredField("children");
            childrenField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<Node> children = (List<Node>) childrenField.get(parent);
            if (children == null) {
                children = new ArrayList<>();
                childrenField.set(parent, children);
            }
            children.add(child);
        } catch (NoSuchFieldException e) {
            // Fallback for older versions where the field might be named "childList".
            try {
                Field childListField = Node.class.getDeclaredField("childList");
                childListField.setAccessible(true);
                @SuppressWarnings("unchecked")
                List<Node> children = (List<Node>) childListField.get(parent);
                if (children == null) {
                    children = new ArrayList<>();
                    childListField.set(parent, children);
                }
                children.add(child);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to add child via reflection", ex);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to add child via reflection", e);
        }
    }

    @Test
    public void testEquals() {
        // --- basic reflexive, symmetric and null checks --------------------
        Node n1 = new Node(10, "tokenA");
        assertTrue("An object must be equal to itself", n1.equals(n1));
        assertFalse("An object must not be equal to null", n1.equals(null));
        assertFalse("An object must not be equal to an unrelated type", n1.equals("some string"));

        // --- two distinct objects with same type and token must be equal ----
        Node n2 = new Node(10, "tokenA");
        assertTrue("Different instances with same state must be equal", n1.equals(n2));
        assertTrue("Equality must be symmetric", n2.equals(n1));

        // --- changing the token makes them unequal -------------------------
        Node n3 = new Node(10, "differentToken");
        assertFalse("Different token values must break equality", n1.equals(n3));

        // --- adding identical children must preserve equality ----------------
        Node child1 = new Node(20, "child");
        Node child2 = new Node(20, "child");
        addChild(n1, child1);
        addChild(n2, child2);
        assertTrue("Nodes with identical child structures must be equal", n1.equals(n2));

        // --- adding a different child to one side must break equality -------
        Node extraChild = new Node(30, "extra");
        addChild(n1, extraChild);
        assertFalse("Nodes with different child lists must not be equal", n1.equals(n2));

        // --- ensure that the equals implementation is transitive ------------
        Node n4 = new Node(10, "tokenA");
        Node n5 = new Node(10, "tokenA");
        addChild(n4, new Node(20, "child"));
        addChild(n5, new Node(20, "child"));
        assertTrue("n4 equals n5", n4.equals(n5));
        assertTrue("n5 equals n4", n5.equals(n4));

        // transitivity check with a third equal node
        Node n6 = new Node(10, "tokenA");
        addChild(n6, new Node(20, "child"));
        assertTrue("n4 equals n6", n4.equals(n6));
        assertTrue("n5 equals n6", n5.equals(n6));
    }
}
