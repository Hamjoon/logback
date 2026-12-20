package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed version of the test that verifies {@link CompositeNode#toString()}.
 * <p>
 * The original test failed because the {@code LiteralNode} class is not
 * available in the test classpath and the constructor signature of
 * {@code CompositeNode} was incorrect for the version of Logback used in the
 * kata.  To make the test independent of internal Logback classes we create a
 * tiny concrete {@code Node} implementation that behaves like a literal node.
 */
public class CompositeNode_toString_5_STest {

    /**
     * Minimal {@code Node} implementation that simply returns the supplied text
     * from its {@code toString()} method.  This mimics the behaviour of the
     * real {@code LiteralNode} without requiring the actual class.
     */
    private static class SimpleLiteralNode extends Node {
        private final String text;

        SimpleLiteralNode(int tokenType, String text) {
            super(tokenType);
            this.text = text;
        }

        @Override
        public String toString() {
            return text;
        }
    }

    @Test
    public void testToString() {
        // Create a CompositeNode and add two simple literal children.
        CompositeNode composite = new CompositeNode(0);
        SimpleLiteralNode child1 = new SimpleLiteralNode(0, "hello");
        SimpleLiteralNode child2 = new SimpleLiteralNode(0, "world");
        composite.add(child1);
        composite.add(child2);

        // Invoke toString and verify it contains the expected substrings.
        String result = composite.toString();

        assertNotNull("CompositeNode.toString() should not return null", result);
        assertThat("CompositeNode.toString() should contain the text of its children",
                result,
                Matchers.allOf(
                        Matchers.containsString("hello"),
                        Matchers.containsString("world")
                ));
    }
}
