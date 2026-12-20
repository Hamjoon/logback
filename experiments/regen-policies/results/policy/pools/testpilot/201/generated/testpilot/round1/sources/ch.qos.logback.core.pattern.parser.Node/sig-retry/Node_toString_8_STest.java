package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Node#toString()}.
 *
 * The test creates a minimal concrete {@link Node} instance via an anonymous
 * subclass (since {@code Node} itself is not intended to be instantiated
 * directly) and verifies that {@code toString()} never returns {@code null}
 * and that the returned string contains the simple name of the concrete class.
 */
public class Node_toString_8_STest {

    @Test
    public void testToString() {
        // Create a minimal concrete Node instance.
        // Node does not have a no‑arg constructor; use the one‑arg constructor.
        Node concreteNode = new Node(0) {
            // No additional behaviour required for this test.
        };

        // Invoke the method under test.
        String result = concreteNode.toString();

        // The result must not be null.
        assertNotNull("Node.toString() returned null", result);

        // The result should contain the simple class name of the concrete instance.
        String expectedFragment = concreteNode.getClass().getSimpleName();
        assertThat("Node.toString() should contain the class name",
                result, Matchers.containsString(expectedFragment));

        // The result should not be an empty string.
        assertFalse("Node.toString() returned an empty string", result.isEmpty());
    }
}
