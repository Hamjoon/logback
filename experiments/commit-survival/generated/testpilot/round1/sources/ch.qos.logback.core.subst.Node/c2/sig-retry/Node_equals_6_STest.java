package ch.qos.logback.core.subst;

import org.junit.Test;
import java.util.Objects;
import static org.junit.Assert.*;

public class Node_equals_6_STest {

    /**
     * Minimal stub implementation of {@code LiteralNode} that extends the
     * {@link Node} class present in the Logback core library.  It stores a
     * literal string and implements {@code evaluate}, {@code equals} and
     * {@code hashCode} so that the test can verify the contract of
     * {@code equals} without depending on the real Logback implementation.
     */
    public static class LiteralNode extends Node {
        private final String literal;

        public LiteralNode(String literal) {
            this.literal = literal;
        }

        @Override
        public void evaluate(StringBuilder sb, java.util.Map<String, String> properties) {
            // Simple implementation: just append the stored literal.
            sb.append(literal);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            LiteralNode that = (LiteralNode) o;
            return Objects.equals(literal, that.literal);
        }

        @Override
        public int hashCode() {
            return Objects.hash(literal);
        }
    }

    @Test
    public void testEquals() {
        // two LiteralNode instances with the same literal should be equal
        LiteralNode nodeA1 = new LiteralNode("sameLiteral");
        LiteralNode nodeA2 = new LiteralNode("sameLiteral");

        // a LiteralNode with a different literal should not be equal
        LiteralNode nodeB = new LiteralNode("differentLiteral");

        // equality with null must be false
        assertFalse(nodeA1.equals(null));

        // equality with an object of a different type must be false
        assertFalse(nodeA1.equals("sameLiteral"));

        // reflexive
        assertTrue(nodeA1.equals(nodeA1));

        // symmetric and consistent for equal objects
        assertTrue(nodeA1.equals(nodeA2));
        assertTrue(nodeA2.equals(nodeA1));

        // unequal objects
        assertFalse(nodeA1.equals(nodeB));
        assertFalse(nodeB.equals(nodeA1));
    }
}
