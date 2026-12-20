package ch.qos.logback.core.net;

import ch.qos.logback.core.net.QueueFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.LinkedBlockingDeque;

/**
 * Tests for {@link QueueFactory#newLinkedBlockingDeque(int)}.
 */
public class QueueFactory_newLinkedBlockingDeque_1_SDTest {

    @Test
    public void testNewLinkedBlockingDeque() {
        // Create a factory instance (the method is non‑static)
        QueueFactory factory = new QueueFactory();

        // capacity <= 0 should be converted to 1
        LinkedBlockingDeque<String> queueZero = factory.newLinkedBlockingDeque(0);
        assertNotNull("Queue should not be null", queueZero);
        assertThat(queueZero, instanceOf(LinkedBlockingDeque.class));
        // For an empty queue, remainingCapacity equals the configured capacity
        assertEquals("Capacity of zero/negative input should be normalized to 1", 1, queueZero.remainingCapacity());

        // capacity > 0 should be honoured
        int capacity = 5;
        LinkedBlockingDeque<Integer> queueFive = factory.newLinkedBlockingDeque(capacity);
        assertNotNull(queueFive);
        assertEquals("Queue should have the requested capacity", capacity, queueFive.remainingCapacity());

        // Fill the queue to its capacity and verify that further offers fail
        for (int i = 0; i < capacity; i++) {
            assertTrue("Offer should succeed while queue is not full", queueFive.offer(i));
        }
        // Queue is now full; remainingCapacity should be 0
        assertEquals("Queue should be full", 0, queueFive.remainingCapacity());

        // Additional offer must return false (non‑blocking)
        assertFalse("Offer should fail when queue is full", queueFive.offer(999));
    }
}
