package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests for {@link Node#equals(Object)}.
 */
public class Node_equals_5_SBTest {

    @Test
    public void testEquals() throws Exception {
        // same reference
        Node a = createNode(1, "value", null);
        assertTrue("Node should be equal to itself", a.equals(a));

        // identical content
        Node b = createNode(1, "value", null);
        assertTrue("Nodes with same type, value and next should be equal", a.equals(b));
        assertTrue("Symmetry: b should equal a", b.equals(a));

        // different type
        Node c = createNode(2, "value", null);
        assertFalse("Different type must make nodes unequal", a.equals(c));

        // different value
        Node d = createNode(1, "other", null);
        assertFalse("Different value must make nodes unequal", a.equals(d));

        // different next chain
        Node next1 = createNode(3, "next", null);
        Node e = createNode(1, "value", next1);
        Node next2 = createNode(3, "nextDiff", null);
        Node f = createNode(1, "value", next2);
        assertFalse("Different next node must make nodes unequal", e.equals(f));

        // equal next chain (different instances but same content)
        Node next3 = createNode(3, "next", null);
        Node g = createNode(1, "value", next3);
        Node next4 = createNode(3, "next", null);
        Node h = createNode(1, "value", next4);
        assertTrue("Nodes with equal next chains should be equal", g.equals(h));

        // non‑Node object
        assertFalse("Node must not be equal to an object of another class", a.equals("string"));

        // null comparison
        assertFalse("Node must not be equal to null", a.equals(null));
    }

    /**
     * Helper that creates a {@link Node} instance via reflection.
     *
     * @param type  the node type
     * @param value the node value (may be {@code null})
     * @param next  the next node in the chain (may be {@code null})
     * @return a fully initialised {@link Node}
     */
    private Node createNode(int type, String value, Node next) throws Exception {
        // Most Logback versions expose a (int, String) constructor.
        Constructor<Node> ctor;
        try {
            ctor = Node.class.getDeclaredConstructor(int.class, String.class);
        } catch (NoSuchMethodException e) {
            // Fallback to a no‑arg constructor if the above is not present.
            ctor = Node.class.getDeclaredConstructor();
        }
        ctor.setAccessible(true);
        Node node;
        if (ctor.getParameterCount() == 2) {
            node = ctor.newInstance(type, value);
        } else {
            node = ctor.newInstance();
            // set the fields manually when using the no‑arg constructor
            Field typeField = Node.class.getDeclaredField("type");
            typeField.setAccessible(true);
            typeField.setInt(node, type);
            Field valueField = Node.class.getDeclaredField("value");
            valueField.setAccessible(true);
            valueField.set(node, value);
        }

        // set the 'next' field (present in all known implementations)
        Field nextField = Node.class.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(node, next);
        return node;
    }
}
