package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.ParserVisitor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Node#getNext()}.
 */
public class Node_getNext_3_STest {

    /**
     * Minimal concrete implementation of the abstract {@link Node} class
     * required for testing.
     */
    private static class SimpleNode extends Node {
        SimpleNode() {
            super(0); // the type value is irrelevant for this test
        }

        @Override
        public void accept(ParserVisitor visitor) {
            // No‑op: the visitor behaviour is not under test here.
        }
    }

    @Test
    public void testGetNext() {
        SimpleNode first = new SimpleNode();
        SimpleNode second = new SimpleNode();

        // By default the next reference should be null.
        assertNull("Initially, getNext() must return null", first.getNext());

        // Link the first node to the second and verify the linkage.
        first.setNext(second);
        assertSame("After setNext(), getNext() should return the linked node", second, first.getNext());

        // The second node should still have a null next reference.
        assertNull("The second node's next reference should remain null", second.getNext());
    }
}
