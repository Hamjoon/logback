package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.LiteralNode;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Node_setNext_4_SBTest {

    @Test
    public void testSetNext() throws Exception {
        // Arrange: create two concrete Node instances
        LiteralNode first = new LiteralNode("first");
        LiteralNode second = new LiteralNode("second");

        // Act: set the next node
        first.setNext(second);

        // Assert: the private 'next' field of the first node should reference the second node
        Field nextField = Node.class.getDeclaredField("next");
        nextField.setAccessible(true);
        Object actual = nextField.get(first);
        assertSame("setNext should correctly assign the next node", second, actual);
    }
}
