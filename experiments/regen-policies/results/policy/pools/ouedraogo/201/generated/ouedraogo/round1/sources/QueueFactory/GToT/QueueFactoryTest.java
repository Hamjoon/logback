package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.LinkedBlockingDeque;

/**
 * Unit tests for {@link QueueFactory}.
 *
 * The tests cover:
 * <ul>
 *   <li>normal capacity handling</li>
 *   <li>zero or negative capacity (should be coerced to 1)</li>
 *   <li>capacity enforcement of the created queue</li>
 *   <li>behaviour when a {@code null} element is offered to the queue</li>
 * </ul>
 */
public class QueueFactoryTest {

    /**
     * Verify that a positive capacity results in a {@link LinkedBlockingDeque}
     * with the same remaining capacity.
     */
    @Test
    public void testNewLinkedBlockingDeque_normalCapacity() {
        QueueFactory factory = new QueueFactory();
        int capacity = 5;

        LinkedBlockingDeque<Integer> queue = factory.newLinkedBlockingDeque(capacity);

        assertNotNull("Factory should not return null", queue);
        // The queue should be empty initially
        assertEquals("Queue should be empty after creation", 0, queue.size());
        // Remaining capacity should equal the requested capacity
        assertEquals("Remaining capacity should match the requested capacity",
                capacity, queue.remainingCapacity());
    }

    /**
     * Verify that capacities less than 1 are automatically upgraded to 1.
     */
    @Test
    public void testNewLinkedBlockingDeque_zeroOrNegativeCapacity() {
        QueueFactory factory = new QueueFactory();

        // Zero capacity
        LinkedBlockingDeque<String> zeroQueue = factory.newLinkedBlockingDeque(0);
        assertNotNull(zeroQueue);
        assertEquals("Zero capacity should be coerced to 1", 1, zeroQueue.remainingCapacity());

        // Negative capacity
        LinkedBlockingDeque<String> negativeQueue = factory.newLinkedBlockingDeque(-10);
        assertNotNull(negativeQueue);
        assertEquals("Negative capacity should be coerced to 1", 1, negativeQueue.remainingCapacity());
    }

    /**
     * Ensure that the returned queue enforces its capacity: after filling it,
     * further {@code offer} calls must return {@code false}.
     */
    @Test
    public void testQueueCapacityEnforcement() {
        QueueFactory factory = new QueueFactory();
        int capacity = 3;
        LinkedBlockingDeque<String> queue = factory.newLinkedBlockingDeque(capacity);

        // Fill the queue to its capacity
        assertTrue(queue.offer("a"));
        assertTrue(queue.offer("b"));
        assertTrue(queue.offer("c"));
        assertEquals("Queue should be full now", 0, queue.remainingCapacity());

        // Additional offer must fail (non‑blocking)
        assertFalse("Offer should return false when the queue is full", queue.offer("d"));
    }

    /**
     * Verify that offering {@code null} to the created queue throws
     * {@link NullPointerException}, which is the documented behaviour of
     * {@link LinkedBlockingDeque}.
     */
    @Test(expected = NullPointerException.class)
    public void testQueueRejectsNullElement() {
        QueueFactory factory = new QueueFactory();
        LinkedBlockingDeque<Object> queue = factory.newLinkedBlockingDeque(2);
        queue.offer(null); // should throw NPE
    }
}
