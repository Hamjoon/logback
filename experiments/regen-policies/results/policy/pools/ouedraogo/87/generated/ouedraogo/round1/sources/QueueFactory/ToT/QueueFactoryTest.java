package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.LinkedBlockingDeque;

/**
 * JUnit‑4 test suite for {@link QueueFactory}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal behaviour – the queue capacity matches the supplied argument.</li>
 *   <li>Edge case – capacities smaller than 1 are automatically converted to 1.</li>
 *   <li>Functional checks – the returned {@link LinkedBlockingDeque} respects its capacity,
 *       preserves insertion order and updates its size / remaining capacity correctly.</li>
 * </ul>
 */
public class QueueFactoryTest {

    private final QueueFactory factory = new QueueFactory();

    /**
     * Verify that a capacity less than 1 is coerced to 1.
     */
    @Test
    public void newLinkedBlockingDeque_ShouldConvertNonPositiveCapacityToOne() {
        // capacity = 0
        LinkedBlockingDeque<String> qZero = factory.newLinkedBlockingDeque(0);
        assertNotNull(qZero);
        // The deque is empty, therefore remaining capacity equals its total capacity.
        assertEquals(1, qZero.remainingCapacity());

        // capacity = -10
        LinkedBlockingDeque<Integer> qNegative = factory.newLinkedBlockingDeque(-10);
        assertNotNull(qNegative);
        assertEquals(1, qNegative.remainingCapacity());
    }

    /**
     * Verify that a positive capacity is used unchanged.
     */
    @Test
    public void newLinkedBlockingDeque_ShouldUseGivenPositiveCapacity() {
        int requested = 7;
        LinkedBlockingDeque<String> queue = factory.newLinkedBlockingDeque(requested);
        assertNotNull(queue);
        // Queue is empty → remaining capacity equals the requested size.
        assertEquals(requested, queue.remainingCapacity());
    }

    /**
     * The deque must enforce its capacity: once full, {@code offer} returns {@code false}
     * and further insertions are blocked until an element is removed.
     */
    @Test
    public void newLinkedBlockingDeque_ShouldEnforceCapacity() {
        int capacity = 2;
        LinkedBlockingDeque<String> queue = factory.newLinkedBlockingDeque(capacity);

        // Fill the queue
        assertTrue(queue.offer("first"));
        assertTrue(queue.offer("second"));
        assertEquals(capacity, queue.size());
        assertEquals(0, queue.remainingCapacity());

        // Queue is full → offer should fail
        assertFalse(queue.offer("third"));

        // Remove one element, making room for another
        assertEquals("first", queue.poll());
        assertEquals(1, queue.size());
        assertEquals(1, queue.remainingCapacity());

        // Now we can insert again
        assertTrue(queue.offer("third"));
        assertEquals(2, queue.size());
    }

    /**
     * Elements must be dequeued in FIFO order, confirming that the deque behaves as a queue.
     */
    @Test
    public void newLinkedBlockingDeque_ShouldPreserveInsertionOrder() {
        LinkedBlockingDeque<String> queue = factory.newLinkedBlockingDeque(3);
        String[] payload = {"alpha", "beta", "gamma"};

        // Insert elements
        for (String s : payload) {
            assertTrue(queue.offer(s));
        }

        // Dequeue and verify order
        for (String expected : payload) {
            assertEquals(expected, queue.poll());
        }

        // After removing all elements the queue must be empty
        assertEquals(0, queue.size());
        assertEquals(3, queue.remainingCapacity());
    }

    /**
     * Ensure the generic type is preserved – the factory must return a queue that
     * accepts the declared element type without a {@code ClassCastException}.
     */
    @Test
    @SuppressWarnings("unchecked")
    public void newLinkedBlockingDeque_ShouldReturnCorrectGenericType() {
        LinkedBlockingDeque<Integer> intQueue = factory.newLinkedBlockingDeque(5);
        assertTrue(intQueue.offer(42));
        assertEquals(Integer.valueOf(42), intQueue.poll());

        // The following line would not compile if the generic type were incorrect,
        // which is the compile‑time guarantee we want to demonstrate.
        LinkedBlockingDeque<String> stringQueue = factory.newLinkedBlockingDeque(5);
        assertTrue(stringQueue.offer("test"));
        assertEquals("test", stringQueue.poll());
    }
}
