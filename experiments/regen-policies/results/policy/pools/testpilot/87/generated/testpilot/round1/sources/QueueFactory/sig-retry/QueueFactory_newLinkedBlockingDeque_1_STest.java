package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.LinkedBlockingDeque;

public class QueueFactory_newLinkedBlockingDeque_1_STest {

    @Test
    public void testNewLinkedBlockingDeque() {
        // QueueFactory's method is non‑static, so we need an instance.
        QueueFactory factory = new QueueFactory();

        // --- valid positive capacity -------------------------------------------------
        LinkedBlockingDeque<String> deque = factory.<String>newLinkedBlockingDeque(3);
        assertNotNull("Deque should not be null for positive capacity", deque);

        // Fill up to the declared capacity
        assertTrue("First element should be accepted", deque.offer("a"));
        assertTrue("Second element should be accepted", deque.offer("b"));
        assertTrue("Third element should be accepted", deque.offer("c"));

        // The deque is now full; further offers must be rejected (return false)
        assertFalse("Offer should be rejected when deque is full", deque.offer("d"));

        // --- zero capacity -----------------------------------------------------------
        LinkedBlockingDeque<Integer> zeroDeque = factory.<Integer>newLinkedBlockingDeque(0);
        assertNotNull("Deque with zero capacity should not be null", zeroDeque);
        // No element can be added
        assertFalse("Offer must be rejected for zero‑capacity deque", zeroDeque.offer(1));

        // --- negative capacity --------------------------------------------------------
        try {
            factory.<Object>newLinkedBlockingDeque(-1);
            fail("Expected IllegalArgumentException for negative capacity");
        } catch (IllegalArgumentException expected) {
            // Expected path
        }
    }
}
