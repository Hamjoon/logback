package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link Node#toString()} implementation.
 */
public class Node_toString_2_STest {

    @Test
    public void testToString() {
        // Create a minimal concrete Node implementation using the appropriate constructor.
        Node node = new Node(Node.Type.LITERAL) {
            @Override
            public void evaluate(StringBuilder sb, PropertyContainer container) {
                // No‑op for this test.
            }
        };

        // Invoke the method under test.
        String result = node.toString();

        // Basic sanity checks.
        assertNotNull("toString() should never return null", result);
        // The default implementation in Logback includes the simple class name.
        assertThat("toString() should contain the class name", result,
                Matchers.containsString(Node.class.getSimpleName()));
    }
}
