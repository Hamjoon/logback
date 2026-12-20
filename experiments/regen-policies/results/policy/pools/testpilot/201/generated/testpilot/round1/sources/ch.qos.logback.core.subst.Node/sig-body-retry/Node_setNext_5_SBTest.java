package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class Node_setNext_5_SBTest {

    /**
     * Simple concrete implementation of the abstract {@link Node} class.
     * The {@code evaluate} method is a no‑op because the test only concerns
     * the {@code setNext} behaviour.
     *
     * The {@link Node} class does not provide a no‑arg constructor; it requires
     * a {@code Type} and an {@code Object} (and optionally a third argument).
     * For the purpose of this test we can pass {@code null} values – the
     * constructor only stores them for later use and they are not accessed by
     * the {@code setNext} logic we are exercising.
     */
    private static class TestNode extends Node {
        TestNode() {
            // Node has constructors Node(Type, Object) and Node(Type, Object, Object)
            // Passing nulls is sufficient for this test.
            super(null, null);
        }

        @Override
        public void evaluate(StringBuilder sbuf,
                             PropertyContainer container,
                             Map<String, String> properties) {
            // no‑op for this test
        }
    }

    @Test
    public void testSetNext() throws Exception {
        // arrange
        TestNode first = new TestNode();
        TestNode second = new TestNode();

        // obtain the private 'next' field via reflection
        Field nextField = Node.class.getDeclaredField("next");
        nextField.setAccessible(true);

        // act & assert – initially the next reference must be null
        assertNull("Initially next should be null", nextField.get(first));

        // set a non‑null next node
        first.setNext(second);
        assertSame("After setNext, next should reference the supplied node",
                second, nextField.get(first));

        // set the next reference back to null
        first.setNext(null);
        assertNull("After setting null, next should be null again",
                nextField.get(first));
    }
}
