package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_equals_5_SBTest {

    @Test
    public void testEquals() {
        // basic reflexive property
        Node n1 = new Node();
        n1.type = 1;
        n1.value = "a";
        n1.next = null;
        assertTrue(n1.equals(n1));

        // equality with another identical node
        Node n2 = new Node();
        n2.type = 1;
        n2.value = "a";
        n2.next = null;
        assertTrue(n1.equals(n2));
        assertTrue(n2.equals(n1));

        // comparison with null and different class
        assertFalse(n1.equals(null));
        assertFalse(n1.equals("some string"));

        // different type
        Node n3 = new Node();
        n3.type = 2;               // different type
        n3.value = "a";
        n3.next = null;
        assertFalse(n1.equals(n3));

        // different value
        Node n4 = new Node();
        n4.type = 1;
        n4.value = "b";            // different value
        n4.next = null;
        assertFalse(n1.equals(n4));

        // equality when next chain is identical
        Node n5 = new Node();
        n5.type = 1;
        n5.value = "a";
        Node next1 = new Node();
        next1.type = 3;
        next1.value = "c";
        next1.next = null;
        n5.next = next1;

        Node n6 = new Node();
        n6.type = 1;
        n6.value = "a";
        Node next2 = new Node();
        next2.type = 3;
        next2.value = "c";
        next2.next = null;
        n6.next = next2;

        assertTrue(n5.equals(n6));
        assertTrue(n6.equals(n5));

        // inequality when next chain differs
        Node n7 = new Node();
        n7.type = 1;
        n7.value = "a";
        Node next3 = new Node();
        next3.type = 4;            // different type in the next node
        next3.value = "d";
        next3.next = null;
        n7.next = next3;

        assertFalse(n5.equals(n7));
        assertFalse(n7.equals(n5));
    }
}
