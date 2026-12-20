package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link Node#toString()}.
 */
public class Node_toString_8_SBTest {

    @Test
    public void testToString() throws Exception {
        // Create a LITERAL node with a known value.
        Node literalNode = new Node(Node.Type.LITERAL, "myValue");

        // Mock a successor node so we can control its toString() output.
        Node nextMock = Mockito.mock(Node.class);
        Mockito.when(nextMock.toString()).thenReturn("NEXT_NODE_STRING");

        // Inject the mock as the 'next' field of the literal node via reflection.
        Field nextField = Node.class.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(literalNode, nextMock);

        // Expected format: LITERAL(<value>)<nextNodeString>
        String expected = "LITERAL(myValue)NEXT_NODE_STRING";

        // Verify that toString() produces the expected string.
        assertEquals(expected, literalNode.toString());

        // Verify that the mock's toString() was indeed called.
        Mockito.verify(nextMock).toString();
    }
}
