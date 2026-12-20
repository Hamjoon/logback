package ch.qos.logback.core.net;

import ch.qos.logback.core.net.QueueFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.LinkedBlockingDeque;

public class QueueFactory_newLinkedBlockingDeque_1_STest {

    @Test
    public void testNewLinkedBlockingDeque() {
        // Create a factory instance – the method is non‑static
        QueueFactory factory = new QueueFactory();

        // Positive capacity – verify deque is created, empty and respects the capacity limit
        int capacity = 3;
        LinkedBlockingDeque<Integer> deque = factory.newLinkedBlockingDeque(capacity);
        assertNotNull("Deque should not be null", deque);
        assertTrue("Deque should be empty initially", deque.isEmpty());

        // Fill up to the declared capacity
        assertTrue("First element should be accepted", deque.offer(1));
        assertTrue("Second element should be accepted", deque.offer(2));
        assertTrue("Third element should be accepted", deque.offer(3));

        // The deque is now full – a non‑blocking offer must return false
        assertFalse("Fourth element should be rejected because deque is full", deque.offer(4));

        // Zero capacity – should throw IllegalArgumentException
        try {
            factory.newLinkedBlockingDeque(0);
            fail("Expected IllegalArgumentException for zero capacity");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Negative capacity – should also throw IllegalArgumentException
        try {
            factory.newLinkedBlockingDeque(-5);
            fail("Expected IllegalArgumentException for negative capacity");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
