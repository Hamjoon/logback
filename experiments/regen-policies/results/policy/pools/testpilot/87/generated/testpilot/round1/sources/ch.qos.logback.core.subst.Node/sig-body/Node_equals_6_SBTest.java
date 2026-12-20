package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Node;
import org.junit.Test;
import static org.junit.Assert.*;

public class Node_equals_6_SBTest {

    @Test
    public void testEquals() {
        // reflexive
        Node n1 = new Node(Node.Type.LITERAL, "payload");
        assertTrue("Object must be equal to itself", n1.equals(n1));

        // null comparison
        assertFalse("Object must not be equal to null", n1.equals(null));

        // different class comparison
        assertFalse("Object must not be equal to an instance of another class", n1.equals("some string"));

        // build a complex node graph for positive equality test
        Node n1Next = new Node(Node.Type.VARIABLE, "next");
        Node n1Default = new Node(Node.Type.LITERAL, "default");
        n1.next = n1Next;
        n1.defaultPart = n1Default;

        Node n2 = new Node(Node.Type.LITERAL, "payload");
        Node n2Next = new Node(Node.Type.VARIABLE, "next");
        Node n2Default = new Node(Node.Type.LITERAL, "default");
        n2.next = n2Next;
        n2.defaultPart = n2Default;

        assertTrue("Identical node structures must be equal", n1.equals(n2));
        assertTrue("Equality must be symmetric", n2.equals(n1));

        // different type
        Node nDiffType = new Node(Node.Type.VARIABLE, "payload");
        nDiffType.next = n1Next;
        nDiffType.defaultPart = n1Default;
        assertFalse("Nodes with different type must not be equal", n1.equals(nDiffType));

        // different payload
        Node nDiffPayload = new Node(Node.Type.LITERAL, "different");
        nDiffPayload.next = n1Next;
        nDiffPayload.defaultPart = n1Default;
        assertFalse("Nodes with different payload must not be equal", n1.equals(nDiffPayload));

        // different defaultPart
        Node nDiffDefault = new Node(Node.Type.LITERAL, "payload");
        nDiffDefault.next = n1Next;
        nDiffDefault.defaultPart = new Node(Node.Type.LITERAL, "other");
        assertFalse("Nodes with different defaultPart must not be equal", n1.equals(nDiffDefault));

        // different next
        Node nDiffNext = new Node(Node.Type.LITERAL, "payload");
        nDiffNext.next = new Node(Node.Type.VARIABLE, "other");
        nDiffNext.defaultPart = n1Default;
        assertFalse("Nodes with different next must not be equal", n1.equals(nDiffNext));
    }
}
