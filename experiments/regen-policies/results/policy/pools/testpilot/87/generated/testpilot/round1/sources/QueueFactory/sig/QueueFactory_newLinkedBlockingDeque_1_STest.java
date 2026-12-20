package ch.qos.logback.core.net;

import ch.qos.logback.core.net.QueueFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.LinkedBlockingDeque;

public class QueueFactory_newLinkedBlockingDeque_1_STest {

    @Test
    public void testNewLinkedBlockingDeque() {
        // --- valid positive capacity -------------------------------------------------
        LinkedBlockingDeque<String> deque = QueueFactory.newLinkedBlockingDeque(3);
        assertNotNull("Deque should not be null for positive capacity", deque);

        // Fill up to the declared capacity
        assertTrue("First element should be accepted", deque.offer("a"));
        assertTrue("Second element should be accepted", deque.offer("b"));
        assertTrue("Third element should be accepted", deque.offer("c"));

        // The deque is now full; further offers must be rejected (return false)
        assertFalse("Offer should be rejected when deque is full", deque.offer("d"));

        // --- zero capacity -----------------------------------------------------------
        LinkedBlockingDeque<Integer> zeroDeque = QueueFactory.newLinkedBlockingDeque(0);
        assertNotNull("Deque with zero capacity should not be null", zeroDeque);
        // No element can be added
        assertFalse("Offer must be rejected for zero‑capacity deque", zeroDeque.offer(1));

        // --- negative capacity --------------------------------------------------------
        try {
            QueueFactory.newLinkedBlockingDeque(-1);
            fail("Expected IllegalArgumentException for negative capacity");
        } catch (IllegalArgumentException expected) {
            // Expected path
        }
    }
}
