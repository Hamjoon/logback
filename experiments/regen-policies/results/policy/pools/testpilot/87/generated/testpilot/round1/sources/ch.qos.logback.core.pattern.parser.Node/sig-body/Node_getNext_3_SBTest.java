package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Node_getNext_3_SBTest {

    @Test
    public void testGetNext() {
        // Create two Node instances
        Node first = new Node();
        Node second = new Node();

        // By default the next reference should be null
        assertNull("Initially, first.getNext() must be null", first.getNext());

        // Set the next reference and verify that getNext returns the expected node
        first.setNext(second);
        assertSame("After setting, first.getNext() should return the node that was set",
                second, first.getNext());

        // The second node's next reference should still be null
        assertNull("second.getNext() should still be null", second.getNext());
    }
}
