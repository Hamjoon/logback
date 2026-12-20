package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_setNext_4_SBTest {

    @Test
    public void testSetNext() {
        // Create two concrete Node instances via anonymous subclasses
        Node first = new Node() {};
        Node second = new Node() {};

        // Initially the 'next' reference should be null
        assertNull("Initially next should be null", first.getNext());

        // Set the next node and verify the assignment
        first.setNext(second);
        assertSame("setNext should assign the given node as next", second, first.getNext());

        // Reset the next reference to null and verify
        first.setNext(null);
        assertNull("setNext should allow resetting to null", first.getNext());
    }
}
