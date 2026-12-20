package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.LinkedBlockingDeque;

/**
 * Unit tests for {@link QueueFactory}.
 */
public class QueueFactoryTest {

    /**
     * Verify that a positive capacity is honoured and that the queue
     * behaves as a bounded {@link LinkedBlockingDeque}.
     */
    @Test
    public void testPositiveCapacityIsHonoured() {
        QueueFactory factory = new QueueFactory();
        int capacity = 5;
        LinkedBlockingDeque<String> queue = factory.newLinkedBlockingDeque(capacity);
        assertNotNull("Factory should not return null", queue);

        // Fill the queue up to its capacity – each offer should succeed.
        for (int i = 0; i < capacity; i++) {
            boolean offered = queue.offer("elem-" + i);
            assertTrue("Element " + i + " should be accepted", offered);
        }

        // The queue is now full; the next offer must fail (return false).
        boolean extraOffer = queue.offer("extra");
        assertFalse("Queue should reject elements beyond its capacity", extraOffer);
    }

    /**
     * Verify that capacities less than one are converted to a capacity of one.
     */
    @Test
    public void testZeroOrNegativeCapacityIsConvertedToOne() {
        QueueFactory factory = new QueueFactory();

        // Test with zero
        LinkedBlockingDeque<Integer> zeroQueue = factory.newLinkedBlockingDeque(0);
        assertNotNull(zeroQueue);
        assertTrue(zeroQueue.offer(1));          // first element accepted
        assertFalse(zeroQueue.offer(2));         // second element rejected

        // Test with a negative number
        LinkedBlockingDeque<Integer> negativeQueue = factory.newLinkedBlockingDeque(-10);
        assertNotNull(negativeQueue);
        assertTrue(negativeQueue.offer(42));     // first element accepted
        assertFalse(negativeQueue.offer(43));    // second element rejected
    }

    /**
     * Verify that the generic type parameter is preserved at compile time.
     * The test adds and retrieves an {@link Integer} to ensure type safety.
     */
    @Test
    public void testGenericTypePreservation() {
        QueueFactory factory = new QueueFactory();
        LinkedBlockingDeque<Integer> intQueue = factory.<Integer>newLinkedBlockingDeque(2);
        assertTrue(intQueue.offer(100));
        assertTrue(intQueue.offer(200));

        // Retrieve elements and check their types/values.
        Integer first = intQueue.poll();
        Integer second = intQueue.poll();

        assertEquals(Integer.valueOf(100), first);
        assertEquals(Integer.valueOf(200), second);
    }

    /**
     * Verify that the queue returned is a true {@link LinkedBlockingDeque}
     * by exercising both ends (head and tail) of the deque.
     */
    @Test
    public void testDequeOperationsRespectOrder() {
        QueueFactory factory = new QueueFactory();
        LinkedBlockingDeque<String> deque = factory.newLinkedBlockingDeque(3);

        // Add elements to both ends.
        deque.addFirst("head");
        deque.addLast("tail");
        deque.addFirst("newHead");

        // Expected order: newHead, head, tail
        assertEquals("newHead", deque.pollFirst());
        assertEquals("head", deque.pollFirst());
        assertEquals("tail", deque.pollFirst());
        assertTrue("Deque should be empty after removing all elements", deque.isEmpty());
    }

    /**
     * Verify that calling {@code newLinkedBlockingDeque} with the maximum
     * integer value does not cause an exception and respects the bound.
     */
    @Test
    public void testVeryLargeCapacity() {
        QueueFactory factory = new QueueFactory();
        int hugeCapacity = Integer.MAX_VALUE;
        LinkedBlockingDeque<Object> hugeQueue = factory.newLinkedBlockingDeque(hugeCapacity);
        assertNotNull(hugeQueue);
        // We cannot fill such a large queue in a unit test, but we can verify that
        // a single offer succeeds, proving that the queue was constructed.
        assertTrue(hugeQueue.offer(new Object()));
    }
}
