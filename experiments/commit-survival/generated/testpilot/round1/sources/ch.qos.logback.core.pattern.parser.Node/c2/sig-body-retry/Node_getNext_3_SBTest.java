package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_getNext_3_SBTest {

    @Test
    public void testGetNext() {
        // Create a node and verify that its next reference is initially null
        Node first = new Node(0);
        assertNull("Initially, next should be null", first.getNext());

        // Create a second node, link it, and verify the linkage
        Node second = new Node(0);
        first.setNext(second);
        assertSame("After setting, getNext should return the linked node", second, first.getNext());

        // Add a third node to the chain and verify both links independently
        Node third = new Node(0);
        second.setNext(third);
        assertSame("Second node should return its own next node", third, second.getNext());
        assertSame("First node's next should remain unchanged", second, first.getNext());
    }
}
