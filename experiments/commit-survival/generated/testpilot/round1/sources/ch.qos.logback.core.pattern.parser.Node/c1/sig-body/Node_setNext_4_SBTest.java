package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.*;

public class Node_setNext_4_SBTest {

    @Test
    public void testSetNext() {
        // Create two concrete Node instances via anonymous subclasses
        Node first = new Node() {};
        Node second = new Node() {};

        // Initially, the next reference should be null
        assertNull("Initial next should be null", first.getNext());

        // Set the next node and verify the reference is stored
        first.setNext(second);
        assertSame("Next node should be the one that was set", second, first.getNext());

        // Replace the next node with a different instance
        Node third = new Node() {};
        first.setNext(third);
        assertSame("Next node should be replaced with the new node", third, first.getNext());

        // Clear the next reference by setting it to null
        first.setNext(null);
        assertNull("Next node should be null after clearing", first.getNext());
    }
}
