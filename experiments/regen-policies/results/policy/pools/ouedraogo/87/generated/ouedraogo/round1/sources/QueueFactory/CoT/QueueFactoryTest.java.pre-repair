package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.LinkedBlockingDeque;

/**
 * Unit tests for {@link QueueFactory}.
 */
public class QueueFactoryTest {

    /**
     * Verifies that a normal (positive) capacity creates a queue with the exact requested capacity.
     */
    @Test
    public void testNewLinkedBlockingDeque_NormalCapacity() {
        QueueFactory factory = new QueueFactory();
        int capacity = 5;
        LinkedBlockingDeque<String> queue = factory.<String>newLinkedBlockingDeque(capacity);

        assertNotNull("Factory should not return null", queue);
        assertEquals("Queue should be empty initially", 0, queue.size());
        assertEquals("Remaining capacity should equal the requested capacity",
                capacity, queue.remainingCapacity());
    }

    /**
     * Verifies that a capacity of zero is converted to one.
     */
    @Test
    public void testNewLinkedBlockingDeque_ZeroCapacity() {
        QueueFactory factory = new QueueFactory();
        LinkedBlockingDeque<Integer> queue = factory.<Integer>newLinkedBlockingDeque(0);

        assertNotNull(queue);
        assertEquals(1, queue.remainingCapacity());

        // The queue should accept exactly one element.
        assertTrue(queue.offer(10));
        assertEquals(0, queue.remainingCapacity());

        // Adding a second element must fail (offer returns false) because the queue is full.
        assertFalse(queue.offer(20));
    }

    /**
     * Verifies that a negative capacity is also converted to one.
     */
    @Test
    public void testNewLinkedBlockingDeque_NegativeCapacity() {
        QueueFactory factory = new QueueFactory();
        LinkedBlockingDeque<String> queue = factory.<String>newLinkedBlockingDeque(-42);

        assertNotNull(queue);
        assertEquals(1, queue.remainingCapacity());

        // Confirm normal queue behaviour with the adjusted capacity.
        assertTrue(queue.offer("first"));
        assertFalse(queue.offer("second"));
    }

    /**
     * Checks that the returned queue respects its capacity when elements are added and removed.
     */
    @Test
    public void testQueueBehavior_WithElements() throws InterruptedException {
        QueueFactory factory = new QueueFactory();
        int capacity = 3;
        LinkedBlockingDeque<String> queue = factory.<String>newLinkedBlockingDeque(capacity);

        // Fill the queue to its capacity.
        assertTrue(queue.offer("a"));
        assertTrue(queue.offer("b"));
        assertTrue(queue.offer("c"));
        assertEquals(0, queue.remainingCapacity());

        // The queue should now reject further offers.
        assertFalse(queue.offer("d"));

        // Remove one element and verify capacity is restored.
        String removed = queue.poll();
        assertThat(removed, anyOf(is("a"), is("b"), is("c")));
        assertEquals(1, queue.remainingCapacity());

        // Now we can add another element.
        assertTrue(queue.offer("e"));
        assertEquals(0, queue.remainingCapacity());
    }

    /**
     * Ensures that the generic type parameter is correctly preserved.
     */
    @Test
    public void testGenericTypePreservation() {
        QueueFactory factory = new QueueFactory();

        // Create a queue for a custom type (here we simply use Integer).
        LinkedBlockingDeque<Integer> intQueue = factory.<Integer>newLinkedBlockingDeque(2);
        assertTrue(intQueue.offer(100));
        assertTrue(intQueue.offer(200));

        // The queue should contain exactly the integers we added.
        assertEquals(Integer.valueOf(100), intQueue.poll());
        assertEquals(Integer.valueOf(200), intQueue.poll());
    }

    /**
     * Stress test with the smallest allowed capacity (1) to confirm no unexpected exceptions.
     */
    @Test
    public void testCapacityOne_NoException() {
        QueueFactory factory = new QueueFactory();
        LinkedBlockingDeque<Object> queue = factory.<Object>newLinkedBlockingDeque(1);
        assertNotNull(queue);
        assertEquals(1, queue.remainingCapacity());

        // Adding and removing repeatedly should never throw.
        for (int i = 0; i < 100; i++) {
            assertTrue(queue.offer(new Object()));
            assertEquals(0, queue.remainingCapacity());
            assertNotNull(queue.poll());
            assertEquals(1, queue.remainingCapacity());
        }
    }
}
