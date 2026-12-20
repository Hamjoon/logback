package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Node;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Node#equals(Object)}.
 */
public class Node_equals_6_SBTest {

    @Test
    public void testEquals() throws Exception {
        // basic reflexive check
        Node n1 = new Node(Node.Type.LITERAL, "payload");
        assertTrue("Node must be equal to itself", n1.equals(n1));

        // two nodes with identical state are equal
        Node n2 = new Node(Node.Type.LITERAL, "payload");
        assertTrue("Nodes with same type and payload must be equal", n1.equals(n2));
        assertTrue("Equality must be symmetric", n2.equals(n1));

        // different type -> not equal
        // NOTE: the enum constant for a non‑literal token is START (the name changed in newer Logback versions)
        Node diffType = new Node(Node.Type.START, "payload");
        assertFalse("Different type should make nodes unequal", n1.equals(diffType));

        // different payload -> not equal
        Node diffPayload = new Node(Node.Type.LITERAL, "other");
        assertFalse("Different payload should make nodes unequal", n1.equals(diffPayload));

        // both payloads null -> still equal
        Node nullPayload1 = new Node(Node.Type.LITERAL, null);
        Node nullPayload2 = new Node(Node.Type.LITERAL, null);
        assertTrue("Both payloads null should be equal", nullPayload1.equals(nullPayload2));

        // defaultPart handling
        Node defaultA = new Node(Node.Type.LITERAL, "def");
        Node defaultB = new Node(Node.Type.LITERAL, "def");
        setField(n1, "defaultPart", defaultA);
        setField(n2, "defaultPart", defaultB);
        assertTrue("Nodes with equal defaultPart must be equal", n1.equals(n2));

        // different defaultPart -> not equal
        Node defaultDiff = new Node(Node.Type.LITERAL, "different");
        setField(n2, "defaultPart", defaultDiff);
        assertFalse("Nodes with different defaultPart must be unequal", n1.equals(n2));

        // next handling
        Node nextA = new Node(Node.Type.LITERAL, "next");
        Node nextB = new Node(Node.Type.LITERAL, "next");
        setField(n1, "next", nextA);
        setField(n2, "next", nextB);
        // restore equal defaultPart for this part of the test
        setField(n2, "defaultPart", defaultA);
        assertTrue("Nodes with equal next must be equal", n1.equals(n2));

        // different next -> not equal
        Node nextDiff = new Node(Node.Type.LITERAL, "otherNext");
        setField(n2, "next", nextDiff);
        assertFalse("Nodes with different next must be unequal", n1.equals(n2));

        // null comparison
        assertFalse("Node must not be equal to null", n1.equals(null));

        // different class comparison
        assertFalse("Node must not be equal to an object of another class", n1.equals("some string"));
    }

    /**
     * Utility to set a (possibly private) field on a {@link Node} instance.
     */
    private static void setField(Node target, String fieldName, Node value) throws Exception {
        Field f = Node.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
