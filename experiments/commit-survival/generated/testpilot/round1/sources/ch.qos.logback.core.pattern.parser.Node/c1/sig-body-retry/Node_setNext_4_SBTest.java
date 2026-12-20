package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_setNext_4_SBTest {

    @Test
    public void testSetNext() {
        // Create two concrete Node instances via anonymous subclasses.
        // The Node class does not have a no‑arg constructor; it requires at least a type.
        // We use a dummy type value (e.g., 0) which is acceptable for the purpose of this test.
        Node first = new Node(0) {};
        Node second = new Node(0) {};

        // Initially, the next reference should be null
        assertNull("Initial next should be null", first.getNext());

        // Set the next node and verify the reference is stored
        first.setNext(second);
        assertSame("Next node should be the one that was set", second, first.getNext());

        // Replace the next node with a different instance
        Node third = new Node(0) {};
        first.setNext(third);
        assertSame("Next node should be replaced with the new node", third, first.getNext());

        // Clear the next reference by setting it to null
        first.setNext(null);
        assertNull("Next node should be null after clearing", first.getNext());
    }
}
