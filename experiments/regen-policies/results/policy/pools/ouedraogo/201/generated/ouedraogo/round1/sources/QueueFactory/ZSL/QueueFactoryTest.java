package ch.qos.logback.core.net;

import ch.qos.logback.core.net.QueueFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.LinkedBlockingDeque;

public class QueueFactoryTest {

    /**
     * Verify that a positive capacity results in a queue that can hold exactly that many elements.
     */
    @Test
    public void testPositiveCapacityCreatesQueueWithExactCapacity() {
        QueueFactory factory = new QueueFactory();
        final int capacity = 5;
        LinkedBlockingDeque<Integer> queue = factory.newLinkedBlockingDeque(capacity);

        assertNotNull("Factory should not return null", queue);
        // Fill the queue up to its declared capacity.
        for (int i = 0; i < capacity; i++) {
            assertTrue("Element " + i + " should be accepted", queue.offerLast(i));
        }
        // Queue should now be full; further offers must fail (return false).
        assertFalse("Queue should reject element when full", queue.offerLast(999));

        // Removing one element should free a slot.
        Integer removed = queue.pollFirst();
        assertEquals("Removed element should be the first inserted", Integer.valueOf(0), removed);
        assertTrue("After removal, queue should accept a new element", queue.offerLast(1000));
    }

    /**
     * Verify that a capacity of zero is coerced to one.
     */
    @Test
    public void testZeroCapacityIsConvertedToOne() {
        QueueFactory factory = new QueueFactory();
        LinkedBlockingDeque<String> queue = factory.newLinkedBlockingDeque(0);

        assertNotNull(queue);
        // Capacity should effectively be 1.
        assertTrue("First element should be accepted", queue.offerLast("first"));
        assertFalse("Second element should be rejected", queue.offerLast("second"));
    }

    /**
     * Verify that a negative capacity is coerced to one.
     */
    @Test
    public void testNegativeCapacityIsConvertedToOne() {
        QueueFactory factory = new QueueFactory();
        LinkedBlockingDeque<String> queue = factory.newLinkedBlockingDeque(-10);

        assertNotNull(queue);
        // Capacity should effectively be 1.
        assertTrue("First element should be accepted", queue.offerLast("only"));
        assertFalse("Second element should be rejected", queue.offerLast("extra"));
    }

    /**
     * Ensure that the generic type parameter works as expected.
     */
    @Test
    public void testGenericTypePreservation() {
        QueueFactory factory = new QueueFactory();
        LinkedBlockingDeque<String> queue = factory.newLinkedBlockingDeque(2);

        assertTrue(queue.offerLast("hello"));
        assertTrue(queue.offerLast("world"));
        assertFalse(queue.offerLast("!")); // queue should be full now

        assertThat(queue.pollFirst(), is("hello"));
        assertThat(queue.pollFirst(), is("world"));
        assertNull(queue.pollFirst());
    }

    /**
     * Confirm that the queue returned is a LinkedBlockingDeque instance.
     */
    @Test
    public void testReturnedInstanceType() {
        QueueFactory factory = new QueueFactory();
        LinkedBlockingDeque<Object> queue = factory.newLinkedBlockingDeque(3);
        assertThat(queue, instanceOf(LinkedBlockingDeque.class));
    }

    /**
     * Verify that after reaching capacity, the queue behaves consistently when elements are removed and added again.
     */
    @Test
    public void testCapacityRecoveryAfterRemoval() {
        QueueFactory factory = new QueueFactory();
        LinkedBlockingDeque<Integer> queue = factory.newLinkedBlockingDeque(2);

        assertTrue(queue.offerLast(1));
        assertTrue(queue.offerLast(2));
        assertFalse(queue.offerLast(3)); // full

        // Remove one element and add another; should succeed.
        assertEquals(Integer.valueOf(1), queue.pollFirst());
        assertTrue(queue.offerLast(3));

        // Now the queue should again be full.
        assertFalse(queue.offerLast(4));
    }
}
