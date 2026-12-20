package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Node;
import ch.qos.logback.core.subst.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Node#toString()}.
 */
public class Node_toString_2_STest {

    /**
     * Verifies that {@code Node#toString()} returns a non‑null string that
     * contains the simple name of the concrete {@code Node} implementation.
     */
    @Test
    public void testToString() {
        // Arrange: create a minimal concrete Node implementation.
        Node dummy = new DummyNode();

        // Act: obtain the string representation.
        String result = dummy.toString();

        // Assert: the result must be non‑null and must contain the class name.
        assertNotNull("toString() must not return null", result);
        assertThat("toString() should contain the concrete class name",
                result, Matchers.containsString(DummyNode.class.getSimpleName()));
    }

    /**
     * A minimal concrete {@link Node} used solely for testing {@code toString()}.
     */
    private static class DummyNode extends Node {
        @Override
        public void evaluate(StringBuilder sb, PropertyContainer propertyContainer) {
            // No‑op: this dummy node does not contribute anything to the output.
        }
    }
}
