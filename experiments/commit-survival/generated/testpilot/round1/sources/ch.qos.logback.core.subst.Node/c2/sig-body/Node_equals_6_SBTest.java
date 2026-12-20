package ch.qos.logback.core.subst;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_equals_6_SBTest {

    // Simple concrete subclass to test class‑equality branch
    static class SubNode extends Node {
        SubNode(int type) {
            super(type);
        }
    }

    @Test
    public void testEquals() {
        // ---- equal nodes (all fields identical) ----
        Node a = new Node(Node.LITERAL);
        a.payload = "payload";
        a.defaultPart = new Node(Node.DEFAULT);
        a.next = new Node(Node.PROPERTY);

        Node b = new Node(Node.LITERAL);
        b.payload = "payload";
        b.defaultPart = new Node(Node.DEFAULT);
        b.next = new Node(Node.PROPERTY);

        // reflexive
        assertTrue(a.equals(a));
        // symmetric & transitive (identical content)
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // ---- different type ----
        Node c = new Node(Node.PROPERTY); // different type
        c.payload = "payload";
        c.defaultPart = a.defaultPart;
        c.next = a.next;
        assertFalse(a.equals(c));

        // ---- payload null handling ----
        Node d = new Node(Node.LITERAL);
        d.payload = null;
        d.defaultPart = null;
        d.next = null;

        Node e = new Node(Node.LITERAL);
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
        d.defaultPart = new Node(Node.DEFAULT);
        e.defaultPart = new Node(Node.DEFAULT);
        // make them different objects with different payloads
        d.defaultPart.payload = "def1";
        e.defaultPart.payload = "def2";
        assertFalse(d.equals(e));

        // ---- next inequality ----
        d.defaultPart = null;
        e.defaultPart = null;
        d.next = new Node(Node.END);
        e.next = new Node(Node.END);
        d.next.payload = "next1";
        e.next.payload = "next2";
        assertFalse(d.equals(e));

        // ---- null comparison ----
        assertFalse(a.equals(null));

        // ---- different concrete class ----
        SubNode sub = new SubNode(Node.LITERAL);
        sub.payload = a.payload;
        sub.defaultPart = a.defaultPart;
        sub.next = a.next;
        assertFalse(a.equals(sub));
    }
}
