package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_equals_6_SBTest {

    // Simple concrete subclass to test class‑equality branch
    static class SubNode extends Node {
        SubNode(Node.Type type) {
            // use the two‑argument constructor of Node (payload = null)
            super(type, null);
        }
    }

    @Test
    public void testEquals() {
        // ---- equal nodes (all fields identical) ----
        Node a = new Node(Node.Type.LITERAL, null);
        a.payload = "payload";
        a.defaultPart = new Node(Node.Type.DEFAULT, null);
        a.next = new Node(Node.Type.PROPERTY, null);

        Node b = new Node(Node.Type.LITERAL, null);
        b.payload = "payload";
        b.defaultPart = new Node(Node.Type.DEFAULT, null);
        b.next = new Node(Node.Type.PROPERTY, null);

        // reflexive
        assertTrue(a.equals(a));
        // symmetric & transitive (identical content)
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // ---- different type ----
        Node c = new Node(Node.Type.PROPERTY, null); // different type
        c.payload = "payload";
        c.defaultPart = a.defaultPart;
        c.next = a.next;
        assertFalse(a.equals(c));

        // ---- payload null handling ----
        Node d = new Node(Node.Type.LITERAL, null);
        d.payload = null;
        d.defaultPart = null;
        d.next = null;

        Node e = new Node(Node.Type.LITERAL, null);
        e.payload = null;
        e.defaultPart = null;
        e.next = null;

        assertTrue(d.equals(e));

        // payload inequality
        d.payload = "x";
        e.payload = "y";
        assertFalse(d.equals(e));

        // ---- defaultPart inequality ----
        d.payload = null;
        d.defaultPart = new Node(Node.Type.DEFAULT, null);
        e.defaultPart = new Node(Node.Type.DEFAULT, null);
        // make them different objects with different payloads
        d.defaultPart.payload = "def1";
        e.defaultPart.payload = "def2";
        assertFalse(d.equals(e));

        // ---- next inequality ----
        d.defaultPart = null;
        e.defaultPart = null;
        d.next = new Node(Node.Type.END, null);
        e.next = new Node(Node.Type.END, null);
        d.next.payload = "next1";
        e.next.payload = "next2";
        assertFalse(d.equals(e));

        // ---- null comparison ----
        assertFalse(a.equals(null));

        // ---- different concrete class ----
        SubNode sub = new SubNode(Node.Type.LITERAL);
        sub.payload = a.payload;
        sub.defaultPart = a.defaultPart;
        sub.next = a.next;
        assertFalse(a.equals(sub));
    }
}
