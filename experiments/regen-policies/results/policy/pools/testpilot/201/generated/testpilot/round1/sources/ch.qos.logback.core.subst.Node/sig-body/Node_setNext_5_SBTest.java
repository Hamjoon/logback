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
     */
    private static class TestNode extends Node {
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
