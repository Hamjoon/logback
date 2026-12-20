package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test that {@link Node#getType()} returns the value supplied to the constructor.
 *
 * The original test failed because the {@code NodeVisitor} type could not be found
 * in the version of Logback used for the kata.  To keep the test self‑contained we
 * provide a minimal {@code NodeVisitor} interface that matches the expected
 * signature of {@code Node#accept(NodeVisitor)}.  This interface is only needed
 * for the test – the production code does not rely on any methods of it.
 */
public class Node_getType_1_SDTest {

    /**
     * Minimal placeholder for the missing {@code NodeVisitor} type.
     * The real Logback library defines a richer interface, but for this
     * test we only need the type itself.
     */
    interface NodeVisitor {
        // No methods required for the test.
    }

    @Test
    public void testGetType() {
        final int expectedType = 123;

        // Create an anonymous concrete subclass of the abstract {@code Node} class.
        Node node = new Node(expectedType) {
            @Override
            public void accept(NodeVisitor visitor) {
                // No‑op – the visitor is irrelevant for this test.
            }
        };

        assertEquals(
                "Node#getType() should return the type supplied to the constructor",
                expectedType,
                node.getType()
        );
    }
}
