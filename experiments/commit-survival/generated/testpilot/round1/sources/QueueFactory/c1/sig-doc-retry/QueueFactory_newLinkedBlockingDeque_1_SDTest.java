package ch.qos.logback.core.net;

import ch.qos.logback.core.net.QueueFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.LinkedBlockingDeque;

public class QueueFactory_newLinkedBlockingDeque_1_SDTest {

    @Test
    public void testNewLinkedBlockingDeque() {
        // Create an instance of QueueFactory because newLinkedBlockingDeque is non‑static
        QueueFactory factory = new QueueFactory();

        // ---- Positive capacity ----
        LinkedBlockingDeque<String> positiveQueue = factory.newLinkedBlockingDeque(3);
        assertNotNull("Queue should not be null for positive capacity", positiveQueue);

        // Fill the queue up to its declared capacity
        for (int i = 0; i < 3; i++) {
            assertTrue("Offer should succeed while queue is not full", positiveQueue.offer("elem" + i));
        }
        // The next offer must fail because the queue is full
        assertFalse("Offer should fail when queue is at capacity", positiveQueue.offer("extra"));

        // ---- Zero / negative capacity (should be treated as 1) ----
        LinkedBlockingDeque<Integer> oneElementQueue = factory.newLinkedBlockingDeque(0);
        assertNotNull("Queue should not be null for zero capacity (treated as 1)", oneElementQueue);

        // First element should be accepted
        assertTrue("First offer should succeed for capacity 1", oneElementQueue.offer(1));
        // Second element must be rejected
        assertFalse("Second offer should fail because effective capacity is 1", oneElementQueue.offer(2));
    }
}
