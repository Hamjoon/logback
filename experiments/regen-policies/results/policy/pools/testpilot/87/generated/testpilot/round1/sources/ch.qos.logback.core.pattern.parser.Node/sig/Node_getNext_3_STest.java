package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.LiteralNode;
import org.junit.Test;
import static org.junit.Assert.*;

public class Node_getNext_3_STest {

    @Test
    public void testGetNext() {
        // Create two concrete Node instances (LiteralNode is a concrete subclass of Node)
        LiteralNode first = new LiteralNode(0, "first");
        LiteralNode second = new LiteralNode(0, "second");

        // By default the next reference should be null
        assertNull("Initially, next should be null", first.getNext());

        // Link the first node to the second node
        first.setNext(second);

        // Verify that getNext returns the node we linked
        assertSame("getNext should return the node that was set via setNext", second, first.getNext());

        // Ensure that the second node's next reference is still null (no side‑effects)
        assertNull("The second node's next should still be null", second.getNext());
    }
}
