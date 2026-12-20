package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Method;
import java.lang.reflect.Field;

public class Node_getNext_3_SBTest {

    @Test
    public void testGetNext() throws Exception {
        // Create two Node instances that will call real methods.
        Node first = Mockito.mock(Node.class, Mockito.CALLS_REAL_METHODS);
        Node second = Mockito.mock(Node.class, Mockito.CALLS_REAL_METHODS);

        // By default the next reference should be null.
        assertNull("Initial next should be null", first.getNext());

        // Try to set the next node via a public setter if it exists.
        try {
            Method setNext = Node.class.getMethod("setNext", Node.class);
            setNext.invoke(first, second);
        } catch (NoSuchMethodException e) {
            // If there is no public setter, fall back to direct field access.
            Field nextField = Node.class.getDeclaredField("next");
            nextField.setAccessible(true);
            nextField.set(first, second);
        }

        // Verify that getNext returns the node we set.
        assertSame("getNext should return the node that was set", second, first.getNext());
    }
}
