package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Node;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Node#toString()}.
 */
public class Node_toString_8_SBTest {

    @Test
    public void testToString() throws Exception {
        // ----- LITERAL node -------------------------------------------------
        // Create a concrete Node instance for the LITERAL type.
        Node literalNode = new Node(Node.NodeType.LITERAL, "abc") {
            // No additional behaviour needed.
        };
        // The toString() implementation for LITERAL should produce exactly
        // "LITERAL(<value>)".
        assertEquals("LITERAL(abc)", literalNode.toString());

        // ----- Non‑LITERAL node ---------------------------------------------
        // Use a different node type (e.g. CONVERTER) to exercise the default branch.
        Node nonLiteralNode = new Node(Node.NodeType.CONVERTER) {
            // No additional behaviour needed.
        };
        String nonLiteralString = nonLiteralNode.toString();

        // The default branch delegates to Object.toString(), which yields a string
        // containing the runtime class name and the identity hash code.
        // Verify that the result contains the class name and does NOT contain the
        // LITERAL marker.
        assertTrue("Result should contain the class name",
                nonLiteralString.contains(nonLiteralNode.getClass().getName()));
        assertFalse("Result should not contain LITERAL marker",
                nonLiteralString.contains("LITERAL("));

        // ----- Chain of nodes ------------------------------------------------
        // Link a LITERAL node to a non‑LITERAL node and verify that the string
        // representation concatenates both parts.
        // Use reflection to set the protected 'next' field.
        Field nextField = Node.class.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(literalNode, nonLiteralNode);

        String chainedString = literalNode.toString();

        // The string must start with the LITERAL representation and then contain
        // the representation of the following node.
        assertTrue("Chained string should start with LITERAL part",
                chainedString.startsWith("LITERAL(abc)"));
        assertTrue("Chained string should contain the non‑LITERAL part",
                chainedString.contains(nonLiteralNode.getClass().getName()));
    }
}
