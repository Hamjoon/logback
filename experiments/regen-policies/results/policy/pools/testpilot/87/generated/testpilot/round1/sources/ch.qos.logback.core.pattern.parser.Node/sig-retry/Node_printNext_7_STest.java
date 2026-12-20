package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Node#printNext()}.
 */
public class Node_printNext_7_STest {

    /**
     * Verifies that {@code printNext()} returns an empty string when the node has no
     * {@code next} reference and that it delegates to the {@code next} node when it is
     * present.
     */
    @Test
    public void testPrintNext() throws Exception {
        // --------------------------------------------------------------------
        // 1. A plain Node instance without a next node should return an empty string.
        // --------------------------------------------------------------------
        // The Node class does not have a no‑arg constructor; it requires at least a
        // type identifier. We use a dummy type value (e.g., 0) that is harmless for
        // this test.
        Node plainNode = new Node(0) {
            // No additional behaviour – we just need a concrete instance.
        };
        // The default implementation should yield an empty string when there is no next.
        assertEquals("When there is no next node, printNext() should return an empty string",
                     "", plainNode.printNext());

        // --------------------------------------------------------------------
        // 2. Create a dummy node that overrides printNext() to return a known value.
        // --------------------------------------------------------------------
        class DummyNode extends Node {
            DummyNode() {
                // Call the appropriate super‑constructor; the concrete type value is irrelevant.
                super(0);
            }

            @Override
            public String printNext() {
                return "DUMMY";
            }
        }
        DummyNode dummy = new DummyNode();

        // --------------------------------------------------------------------
        // 3. Wire the dummy node as the 'next' node of the plain node using reflection
        //    (the 'next' field is package‑private in the original Logback source).
        // --------------------------------------------------------------------
        Field nextField = Node.class.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(plainNode, dummy);

        // --------------------------------------------------------------------
        // 4. Now printNext() on the original node should delegate to the dummy node.
        // --------------------------------------------------------------------
        assertEquals("When a next node is present, printNext() should delegate to it",
                     "DUMMY", plainNode.printNext());
    }
}
