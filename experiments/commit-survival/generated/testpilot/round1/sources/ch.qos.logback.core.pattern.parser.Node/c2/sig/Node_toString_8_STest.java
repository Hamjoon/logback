package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Node#toString()}.
 */
public class Node_toString_8_STest {

    @Test
    public void testToString() {
        // Create a minimal concrete subclass of the abstract Node class.
        class TestNode extends Node {
            TestNode(int type) {
                super(type);
            }
        }

        // Instantiate the concrete node with an arbitrary type value.
        Node node = new TestNode(42);

        // Invoke the method under test.
        String result = node.toString();

        // Basic sanity checks – the result must be non‑null and non‑empty.
        assertNotNull("toString() must not return null", result);
        assertFalse("toString() must not return an empty string", result.isEmpty());

        // The default implementation in Node uses the concrete class name in its output.
        // Verify that the string representation contains the name of our concrete subclass.
        assertThat("String representation should contain the concrete class name",
                result, Matchers.containsString("TestNode"));
    }
}
