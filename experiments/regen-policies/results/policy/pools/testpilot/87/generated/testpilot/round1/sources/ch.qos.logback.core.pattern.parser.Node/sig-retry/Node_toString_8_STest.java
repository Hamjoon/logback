package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Node_toString_8_STest {

    @Test
    public void testToString() {
        // Arrange: create a concrete Node instance (LiteralNode) with a known value.
        String literal = "sampleText";
        Node.LiteralNode node = new Node.LiteralNode(literal);

        // Act: invoke the toString implementation from the abstract Node class.
        String result = node.toString();

        // Assert: the result should contain the class name and the literal value.
        // This verifies that Node#toString correctly incorporates the node's value.
        assertThat("toString should contain the class name",
                result, containsString(Node.LiteralNode.class.getSimpleName()));
        assertThat("toString should contain the literal value",
                result, containsString(literal));

        // Additionally, ensure that the string representation is not empty and has a reasonable length.
        assertFalse("toString should not be empty", result.isEmpty());
        assertTrue("toString should be longer than just the class name",
                result.length() > Node.LiteralNode.class.getSimpleName().length());
    }
}
