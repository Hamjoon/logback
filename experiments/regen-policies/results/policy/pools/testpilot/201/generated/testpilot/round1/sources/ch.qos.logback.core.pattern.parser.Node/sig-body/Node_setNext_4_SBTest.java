package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_setNext_4_SBTest {

    @Test
    public void testSetNext() {
        // Create two concrete Node instances using anonymous subclasses
        Node first = new Node() {};
        Node second = new Node() {};

        // Initially, the next reference should be null
        assertNull("Initial next should be null", first.getNext());

        // Set the next node and verify the reference is stored correctly
        first.setNext(second);
        assertSame("After setNext, getNext should return the same instance", second, first.getNext());

        // Overwrite the next reference with another node
        Node third = new Node() {};
        first.setNext(third);
        assertSame("Overwriting next should update the reference", third, first.getNext());

        // Setting next to null should clear the reference
        first.setNext(null);
        assertNull("Setting next to null should clear the reference", first.getNext());
    }
}
