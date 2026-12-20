package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.LiteralNode;
import org.junit.Test;
import static org.junit.Assert.*;

public class Node_toString_2_STest {

    @Test
    public void testToString() {
        // Arrange: create a concrete Node implementation (LiteralNode) with a known token.
        String expected = "sample-token-123";
        LiteralNode node = new LiteralNode(expected);

        // Act: invoke the method under test.
        String actual = node.toString();

        // Assert: the toString implementation should return the original token.
        assertEquals("Node.toString() should return the original token", expected, actual);
    }
}
