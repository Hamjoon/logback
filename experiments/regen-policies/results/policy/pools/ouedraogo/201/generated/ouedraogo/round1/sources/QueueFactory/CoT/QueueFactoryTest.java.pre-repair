package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.LinkedBlockingDeque;

public class QueueFactoryTest {

    // ----------------------------------------------------------------------
    // List of public methods in QueueFactory
    // ----------------------------------------------------------------------
    // 1. <E> LinkedBlockingDeque<E> newLinkedBlockingDeque(int capacity)

    private final QueueFactory factory = new QueueFactory();

    // ----------------------------------------------------------------------
    // Basic functionality tests
    // ----------------------------------------------------------------------

    @Test
    public void testNewLinkedBlockingDeque_DefaultPositiveCapacity() {
        int capacity = 5;
        LinkedBlockingDeque<Integer> queue = factory.newLinkedBlockingDeque(capacity);
        assertNotNull("Queue should not be null", queue);
        // Initially empty
        assertEquals("Queue should be empty initially", 0, queue.size());
        // Remaining capacity should equal the configured capacity
        assertEquals("Remaining capacity should match the requested capacity",
                capacity, queue.remainingCapacity());
    }

    @Test
    public void testNewLinkedBlockingDeque_CapacityOne() {
        int capacity = 1;
        LinkedBlockingDeque<String> queue = factory.newLinkedBlockingDeque(capacity);
        assertNotNull(queue);
        assertEquals(0, queue.size());
        assertEquals(1, queue.remainingCapacity());

        // Adding one element should succeed
        assertTrue(queue.offer("first"));
        assertEquals(0, queue.remainingCapacity());

        // Adding a second element must fail (queue is full)
        try {
            queue.add("second");
            fail("Expected IllegalStateException when adding to a full queue");
        } catch (IllegalStateException expected) {
            // expected
        }
    }

    // ----------------------------------------------------------------------
    // Edge‑case tests for capacity <= 0
    // ----------------------------------------------------------------------

    @Test
    public void testNewLinkedBlockingDeque_ZeroCapacityIsAdjustedToOne() {
        int capacity = 0;
        LinkedBlockingDeque<Integer> queue = factory.newLinkedBlockingDeque(capacity);
        assertNotNull(queue);
        // The factory should have converted the capacity to 1
        assertEquals(1, queue.remainingCapacity());

        // Verify behaviour of a capacity‑1 queue
        assertTrue(queue.offer(42));
        assertEquals(0, queue.remainingCapacity());

        try {
            queue.add(43);
            fail("Expected IllegalStateException when adding beyond adjusted capacity");
        } catch (IllegalStateException expected) {
            // expected
        }
    }

    @Test
    public void testNewLinkedBlockingDeque_NegativeCapacityIsAdjustedToOne() {
        int capacity = -10;
        LinkedBlockingDeque<String> queue = factory.newLinkedBlockingDeque(capacity);
        assertNotNull(queue);
        assertEquals(1, queue.remainingCapacity());

        assertTrue(queue.offer("elem"));
        assertEquals(0, queue.remainingCapacity());

        try {
            queue.add("another");
            fail("Expected IllegalStateException when adding beyond adjusted capacity");
        } catch (IllegalStateException expected) {
            // expected
        }
    }

    // ----------------------------------------------------------------------
    // Generic type handling tests
    // ----------------------------------------------------------------------

    @Test
    public void testNewLinkedBlockingDeque_WithDifferentGenericTypes() {
        // Integer queue
        LinkedBlockingDeque<Integer> intQueue = factory.newLinkedBlockingDeque(3);
        assertTrue(intQueue.offer(1));
        assertTrue(intQueue.offer(2));
        assertTrue(intQueue.offer(3));
        assertEquals(0, intQueue.remainingCapacity());

        // String queue
        LinkedBlockingDeque<String> strQueue = factory.newLinkedBlockingDeque(2);
        assertTrue(strQueue.offer("a"));
        assertTrue(strQueue.offer("b"));
        assertEquals(0, strQueue.remainingCapacity());

        // Verify contents
        assertThat(intQueue, contains(1, 2, 3));
        assertThat(strQueue, contains("a", "b"));
    }

    // ----------------------------------------------------------------------
    // Additional behavioural test: ensure queue blocks correctly when full
    // (using non‑blocking add which should throw IllegalStateException)
    // ----------------------------------------------------------------------

    @Test
    public void testAddThrowsWhenFull() {
        LinkedBlockingDeque<Integer> queue = factory.newLinkedBlockingDeque(2);
        assertTrue(queue.offer(10));
        assertTrue(queue.offer(20));

        // Queue is now full; add() must throw IllegalStateException
        try {
            queue.add(30);
            fail("Expected IllegalStateException because the queue is full");
        } catch (IllegalStateException e) {
            // expected
        }
    }
}
