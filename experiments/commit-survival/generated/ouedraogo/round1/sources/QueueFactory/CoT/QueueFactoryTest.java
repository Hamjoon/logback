package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.LinkedBlockingDeque;

/**
 * Unit tests for {@link QueueFactory}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public method signatures extraction</li>
 *   <li>Basic functionality (capacity handling)</li>
 *   <li>Edge‑case handling for capacities &lt; 1</li>
 *   <li>Capacity enforcement behaviour of the returned queue</li>
 *   <li>Exception thrown by {@code add} when the queue is full</li>
 * </ul>
 */
public class QueueFactoryTest {

    /**
     * Public methods of {@link QueueFactory} (extracted manually):
     * <pre>
     * public <E> LinkedBlockingDeque<E> newLinkedBlockingDeque(int capacity)
     * </pre>
     */

    /** Helper to create a factory instance. */
    private QueueFactory createFactory() {
        return new QueueFactory();
    }

    /**
     * Basic test: a positive capacity should be used unchanged.
     */
    @Test
    public void testNewLinkedBlockingDequeWithPositiveCapacity() {
        QueueFactory factory = createFactory();
        int capacity = 5;
        LinkedBlockingDeque<Integer> queue = factory.<Integer>newLinkedBlockingDeque(capacity);

        // The queue should be empty initially.
        assertTrue("Queue should be empty after creation", queue.isEmpty());

        // Fill the queue up to the requested capacity using offer (non‑blocking).
        for (int i = 0; i < capacity; i++) {
            assertTrue("Offer should succeed while under capacity", queue.offer(i));
        }

        // Now the queue is full: further offer must return false.
        assertFalse("Offer must return false when queue is full", queue.offer(99));
    }

    /**
     * Edge case: capacity of zero is converted to one.
     */
    @Test
    public void testNewLinkedBlockingDequeWithZeroCapacityDefaultsToOne() {
        QueueFactory factory = createFactory();
        LinkedBlockingDeque<String> queue = factory.<String>newLinkedBlockingDeque(0);

        // Verify that we can add exactly one element.
        assertTrue(queue.offer("first"));
        // Second offer must fail because effective capacity is 1.
        assertFalse(queue.offer("second"));
    }

    /**
     * Edge case: negative capacity is also converted to one.
     */
    @Test
    public void testNewLinkedBlockingDequeWithNegativeCapacityDefaultsToOne() {
        QueueFactory factory = createFactory();
        LinkedBlockingDeque<String> queue = factory.<String>newLinkedBlockingDeque(-10);

        // Same expectations as the zero‑capacity case.
        assertTrue(queue.offer("only"));
        assertFalse(queue.offer("extra"));
    }

    /**
     * Verify that {@code add} throws {@link IllegalStateException} when the queue is full.
     */
    @Test(expected = IllegalStateException.class)
    public void testAddThrowsWhenFull() {
        QueueFactory factory = createFactory();
        int capacity = 2;
        LinkedBlockingDeque<Integer> queue = factory.<Integer>newLinkedBlockingDeque(capacity);

        // Fill the queue using add (which throws when full).
        queue.add(1);
        queue.add(2);
        // This third add should trigger IllegalStateException.
        queue.add(3);
    }

    /**
     * Large but reasonable capacity should not cause immediate failures.
     * This test does not fill the queue (to avoid OOM) – it only checks construction.
     */
    @Test
    public void testNewLinkedBlockingDequeWithLargeCapacity() {
        QueueFactory factory = createFactory();
        int largeCapacity = 10_000;
        LinkedBlockingDeque<Integer> queue = factory.<Integer>newLinkedBlockingDeque(largeCapacity);

        // The newly created queue must be empty.
        assertThat(queue, is(empty()));
        // Verify that we can add at least one element.
        assertTrue(queue.offer(42));
    }

    /**
     * Ensure the generic type is preserved (compile‑time check) and that the queue
     * behaves correctly with the chosen type.
     */
    @Test
    public void testGenericTypePreservation() {
        QueueFactory factory = createFactory();
        LinkedBlockingDeque<String> queue = factory.<String>newLinkedBlockingDeque(3);

        assertTrue(queue.offer("a"));
        assertTrue(queue.offer("b"));
        assertTrue(queue.offer("c"));

        // The order of removal must follow FIFO for poll().
        assertEquals("a", queue.poll());
        assertEquals("b", queue.poll());
        assertEquals("c", queue.poll());
        assertTrue(queue.isEmpty());
    }
}
