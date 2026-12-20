package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Minimal stub for {@link ParserVisitor} to satisfy the {@link Node} abstract method signature.
 * The real Logback library provides this class, but it is not available in the test
 * compilation class‑path.  An empty definition is sufficient for the purposes of this
 * unit test.
 */
class ParserVisitor {
    // No implementation needed for the test.
}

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
