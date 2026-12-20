package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.LiteralNode;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Node#setNext(Node)}.
 */
public class Node_setNext_4_STest {

    @Test
    public void testSetNext() {
        // create two distinct nodes
        Node first = new LiteralNode("first");
        Node second = new LiteralNode("second");

        // initially the next reference should be null
        assertNull("Initial next should be null", first.getNext());

        // set the next node and verify the link
        first.setNext(second);
        assertThat("After setNext, getNext should return the same instance",
                first.getNext(), Matchers.sameInstance(second));

        // the second node's next should still be null (no side‑effects)
        assertNull("Second node's next should remain null", second.getNext());

        // setting next to null should clear the reference
        first.setNext(null);
        assertNull("After clearing, next should be null again", first.getNext());
    }
}
