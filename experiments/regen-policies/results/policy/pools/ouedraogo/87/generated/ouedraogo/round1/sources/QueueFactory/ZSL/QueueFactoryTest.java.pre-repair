package ch.qos.logback.core.net;

import ch.qos.logback.core.net.QueueFactory;
import org.junit.Test;

import java.util.concurrent.LinkedBlockingDeque;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class QueueFactoryTest {

    private final QueueFactory factory = new QueueFactory();

    /**
     * Verify that a capacity smaller than 1 is automatically converted to 1.
     * The resulting queue should only accept a single element.
     */
    @Test
    public void testCapacityLessThanOneDefaultsToOne_zero() {
        LinkedBlockingDeque<String> queue = factory.newLinkedBlockingDeque(0);
        assertNotNull("Queue should not be null", queue);
        assertTrue("Queue should be empty initially", queue.isEmpty());

        // First element should be accepted
        assertTrue("First offer must succeed", queue.offer("first"));
        assertEquals("Queue size should be 1 after one element", 1, queue.size());

        // Second element must be rejected because capacity is 1
        assertFalse("Second offer must fail due to capacity 1", queue.offer("second"));
        assertEquals("Queue size must remain 1", 1, queue.size());

        // Removing the element makes space for another
        assertEquals("Polled element must be 'first'", "first", queue.poll());
        assertTrue("Queue should accept a new element after poll", queue.offer("new"));
        assertEquals("Polled element must be 'new'", "new", queue.poll());
    }

    @Test
    public void testCapacityLessThanOneDefaultsToOne_negative() {
        LinkedBlockingDeque<Integer> queue = factory.newLinkedBlockingDeque(-5);
        assertNotNull(queue);
        assertTrue(queue.isEmpty());

        assertTrue(queue.offer(10));
        assertFalse(queue.offer(20)); // should be full
        assertEquals(Integer.valueOf(10), queue.poll());
    }

    /**
     * Verify that a positive capacity creates a queue that can hold exactly that many elements.
     */
    @Test
    public void testPositiveCapacity() {
        int capacity = 5;
        LinkedBlockingDeque<String> queue = factory.newLinkedBlockingDeque(capacity);
        assertNotNull(queue);
        assertTrue(queue.isEmpty());

        // Fill the queue to its capacity
        for (int i = 0; i < capacity; i++) {
            assertTrue("Offer should succeed while not full", queue.offer("elem-" + i));
        }
        assertEquals("Queue size must equal the declared capacity", capacity, queue.size());

        // Next offer must fail
        assertFalse("Offer must fail when queue is full", queue.offer("extra"));

        // Verify FIFO order
        for (int i = 0; i < capacity; i++) {
            assertEquals("Elements must be returned in FIFO order",
                    "elem-" + i, queue.poll());
        }
        assertTrue("Queue must be empty after draining", queue.isEmpty());
    }

    /**
     * Ensure that each call returns a distinct queue instance.
     */
    @Test
    public void testDifferentInstancesAreIndependent() {
        LinkedBlockingDeque<String> q1 = factory.newLinkedBlockingDeque(2);
        LinkedBlockingDeque<String> q2 = factory.newLinkedBlockingDeque(2);

        assertNotSame("Factory should return a new instance each call", q1, q2);

        // Operate on q1
        assertTrue(q1.offer("a"));
        assertTrue(q1.offer("b"));
        assertFalse(q1.offer("c")); // full

        // q2 should still be empty
        assertTrue("q2 must be independent and still empty", q2.isEmpty());
        assertTrue(q2.offer("x"));
        assertEquals("x", q2.poll());
    }

    /**
     * Verify that the generic type is correctly preserved.
     */
    @Test
    public void testGenericTypePreservation() {
        LinkedBlockingDeque<Integer> intQueue = factory.newLinkedBlockingDeque(3);
        assertTrue(intQueue.offer(1));
        assertTrue(intQueue.offer(2));
        assertTrue(intQueue.offer(3));

        assertEquals(Integer.valueOf(1), intQueue.poll());
        assertEquals(Integer.valueOf(2), intQueue.poll());
        assertEquals(Integer.valueOf(3), intQueue.poll());

        // Compile‑time type safety check – the following line would not compile if the generic type were wrong:
        // intQueue.offer("string"); // uncommenting should cause a compilation error
    }

    /**
     * Additional sanity check: the queue returned is indeed a LinkedBlockingDeque.
     */
    @Test
    public void testReturnedTypeIsLinkedBlockingDeque() {
        LinkedBlockingDeque<String> queue = factory.newLinkedBlockingDeque(1);
        assertThat(queue, instanceOf(LinkedBlockingDeque.class));
    }
}
