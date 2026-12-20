package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_equals_5_SBTest {

    @Test
    public void testEquals() {
        // basic reflexive property
        Node n1 = new Node(1, "a");
        n1.next = null;
        assertTrue(n1.equals(n1));

        // equality with another identical node
        Node n2 = new Node(1, "a");
        n2.next = null;
        assertTrue(n1.equals(n2));
        assertTrue(n2.equals(n1));

        // comparison with null and different class
        assertFalse(n1.equals(null));
        assertFalse(n1.equals("some string"));

        // different type
        Node n3 = new Node(2, "a");               // different type
        n3.next = null;
        assertFalse(n1.equals(n3));

        // different value
        Node n4 = new Node(1, "b");            // different value
        n4.next = null;
        assertFalse(n1.equals(n4));

        // equality when next chain is identical
        Node n5 = new Node(1, "a");
        Node next1 = new Node(3, "c");
        next1.next = null;
        n5.next = next1;

        Node n6 = new Node(1, "a");
        Node next2 = new Node(3, "c");
        next2.next = null;
        n6.next = next2;

        assertTrue(n5.equals(n6));
        assertTrue(n6.equals(n5));

        // inequality when next chain differs
        Node n7 = new Node(1, "a");
        Node next3 = new Node(4, "d");            // different type in the next node
        next3.next = null;
        n7.next = next3;

        assertFalse(n5.equals(n7));
        assertFalse(n7.equals(n5));
    }
}
