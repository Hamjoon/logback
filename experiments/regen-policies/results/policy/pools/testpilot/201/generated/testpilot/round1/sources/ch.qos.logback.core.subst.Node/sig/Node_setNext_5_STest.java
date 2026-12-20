package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;

public class Node_setNext_5_STest {

    @Test
    public void testSetNext() {
        // Create a concrete Node instance via an anonymous subclass
        Node first = new Node() {
            @Override
            public void evaluate(StringBuilder sb, PropertyContainer container) {
                // no‑op for testing
            }
        };

        // Create another concrete Node instance to be set as the next node
        Node second = new Node() {
            @Override
            public void evaluate(StringBuilder sb, PropertyContainer container) {
                // no‑op for testing
            }
        };

        // Initially, next should be null
        assertNull(first.getNext());

        // Set the next node and verify the linkage
        first.setNext(second);
        assertSame("setNext should link the provided node", second, first.getNext());

        // Setting next to null should clear the link
        first.setNext(null);
        assertNull("setNext(null) should clear the next reference", first.getNext());
    }
}
