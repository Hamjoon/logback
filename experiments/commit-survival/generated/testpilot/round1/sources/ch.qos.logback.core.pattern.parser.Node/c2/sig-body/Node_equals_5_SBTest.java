package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests for {@link Node#equals(Object)}.
 *
 * The test creates several {@link Node} instances (using reflection when
 * necessary) and checks the contract of {@code equals}:
 * <ul>
 *   <li>reflexivity</li>
 *   <li>symmetry for equal objects</li>
 *   <li>inequality when any of the significant fields differ</li>
 *   <li>proper handling of {@code null} and objects of other types</li>
 * </ul>
 */
public class Node_equals_5_SBTest {

    /**
     * Helper that creates a {@link Node} instance with the given {@code type}
     * and {@code value}.  The method first tries to find a public constructor
     * {@code Node(int, String)}; if such a constructor does not exist it falls
     * back to the no‑arg constructor and sets the fields via reflection.
     */
    private Node createNode(int type, String value) throws Exception {
        // Try the (int, String) constructor first
        try {
            Constructor<Node> ctor = Node.class.getDeclaredConstructor(int.class, String.class);
            ctor.setAccessible(true);
            return ctor.newInstance(type, value);
        } catch (NoSuchMethodException ignored) {
            // No such constructor – use the default one and set fields reflectively
            Constructor<Node> defaultCtor = Node.class.getDeclaredConstructor();
            defaultCtor.setAccessible(true);
            Node node = defaultCtor.newInstance();

            Field typeField = Node.class.getDeclaredField("type");
            typeField.setAccessible(true);
            typeField.setInt(node, type);

            Field valueField = Node.class.getDeclaredField("value");
            valueField.setAccessible(true);
            valueField.set(node, value);

            return node;
        }
    }

    /**
     * Helper that sets the {@code next} field of a {@link Node} via reflection.
     */
    private void setNext(Node node, Node next) throws Exception {
        Field nextField = Node.class.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(node, next);
    }

    @Test
    public void testEquals() throws Exception {
        // ---- equal nodes (reflexive) ---------------------------------------
        Node n1 = createNode(1, "alpha");
        assertTrue("Node must be equal to itself (reflexivity)", n1.equals(n1));

        // ---- equal nodes (different instances, same state) -----------------
        Node n2 = createNode(1, "alpha");
        assertTrue("Two distinct nodes with same type/value and no next must be equal", n1.equals(n2));
        assertTrue("Symmetry", n2.equals(n1));

        // ---- equal nodes with identical next chain -------------------------
        Node next1 = createNode(2, "beta");
        setNext(n1, next1);
        setNext(n2, next1); // same reference for next
        assertTrue("Nodes with identical next reference must be equal", n1.equals(n2));

        // ---- different type ------------------------------------------------
        Node diffType = createNode(99, "alpha");
        setNext(diffType, next1);
        assertFalse("Different type should make nodes unequal", n1.equals(diffType));

        // ---- different value ------------------------------------------------
        Node diffValue = createNode(1, "gamma");
        setNext(diffValue, next1);
        assertFalse("Different value should make nodes unequal", n1.equals(diffValue));

        // ---- different next (different object) -----------------------------
        Node otherNext = createNode(2, "beta"); // equal content but different instance
        setNext(diffValue, otherNext);
        assertFalse("Different next instance (even if equal content) should make nodes unequal", n1.equals(diffValue));

        // ---- null value handling -------------------------------------------
        Node nullVal1 = createNode(3, null);
        Node nullVal2 = createNode(3, null);
        assertTrue("Both values null -> nodes equal", nullVal1.equals(nullVal2));

        // ---- one null value, one non‑null ----------------------------------
        Node mixedNull = createNode(3, "notnull");
        assertFalse("One null value and one non‑null should be unequal", nullVal1.equals(mixedNull));

        // ---- null argument -------------------------------------------------
        assertFalse("Node must not be equal to null", n1.equals(null));

        // ---- different class ------------------------------------------------
        assertFalse("Node must not be equal to an object of another class", n1.equals("some string"));
    }
}
