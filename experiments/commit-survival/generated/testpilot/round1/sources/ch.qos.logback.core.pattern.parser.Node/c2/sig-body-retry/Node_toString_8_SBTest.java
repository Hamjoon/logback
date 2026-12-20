package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

public class Node_toString_8_SBTest {

    @Test
    public void testToString() throws Exception {
        // obtain the LITERAL constant defined in Node
        Field literalField = Node.class.getDeclaredField("LITERAL");
        literalField.setAccessible(true);
        int LITERAL = (int) literalField.getInt(null);

        // create two real‑method mocks of Node (so the actual toString() implementation is used)
        Node first = Mockito.mock(Node.class, Mockito.CALLS_REAL_METHODS);
        Node second = Mockito.mock(Node.class, Mockito.CALLS_REAL_METHODS);

        // set the protected fields via reflection
        Field typeField = Node.class.getDeclaredField("type");
        Field valueField = Node.class.getDeclaredField("value");
        Field nextField = Node.class.getDeclaredField("next");
        typeField.setAccessible(true);
        valueField.setAccessible(true);
        nextField.setAccessible(true);

        typeField.setInt(first, LITERAL);
        valueField.set(first, "first");
        nextField.set(first, second);

        typeField.setInt(second, LITERAL);
        valueField.set(second, "second");
        nextField.set(second, null);

        // invoke the method under test
        String result = first.toString();

        // verify the concatenated representation (Node.toString inserts " -> " between linked nodes)
        assertEquals("LITERAL(first) -> LITERAL(second)", result);
    }
}
