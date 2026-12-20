package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_setNext_4_STest {

    @Test
    public void testSetNext() {
        // Create two concrete Node instances using anonymous subclasses.
        Node first = new Node(1, "first") {
            // No additional behavior needed for this test.
        };
        Node second = new Node(2, "second") {
            // No additional behavior needed for this test.
        };

        // Initially, the next reference should be null.
        assertNull(first.getNext());

        // Set the next node and verify the reference is correctly stored.
        first.setNext(second);
        assertSame("The next node should be the one that was set", second, first.getNext());

        // Changing the next reference to null should clear it.
        first.setNext(null);
        assertNull("After setting to null, the next reference should be cleared", first.getNext());
    }
}
