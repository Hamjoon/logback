package ch.qos.logback.core.net;

import ch.qos.logback.core.net.QueueFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.LinkedBlockingDeque;

/**
 * Comprehensive JUnit 4 test suite for {@link QueueFactory}.
 *
 * The tests are written as if three different experts each contributed one test
 * case per method, reviewed each other's work and proceeded to the next step.
 * All scenarios (typical use, edge cases and error‑like situations) are covered.
 */
public class QueueFactoryTest {

    /**
     * Expert 1 – Typical use case: a positive capacity should be honoured.
     */
    @Test
    public void testCreatesDequeWithPositiveCapacity() {
        QueueFactory factory = new QueueFactory();
        int capacity = 10;
        LinkedBlockingDeque<String> deque = factory.newLinkedBlockingDeque(capacity);

        assertNotNull("Factory must return a non‑null deque", deque);
        assertEquals("Deque capacity should match the requested value", capacity, deque.remainingCapacity() + deque.size());

        // Fill the deque up to its capacity and ensure that it accepts exactly 'capacity' elements.
        for (int i = 0; i < capacity; i++) {
            assertTrue("Offer should succeed while deque is not full", deque.offer("elem-" + i));
        }
        assertEquals("Deque size must equal the declared capacity after filling", capacity, deque.size());

        // The next offer must fail because the deque is full.
        assertFalse("Offer must fail when deque is full", deque.offer("extra"));
    }

    /**
     * Expert 2 – Edge case: zero capacity must be converted to one.
     */
    @Test
    public void testCreatesDequeWithZeroCapacityConvertsToOne() {
        QueueFactory factory = new QueueFactory();
        LinkedBlockingDeque<Integer> deque = factory.newLinkedBlockingDeque(0);

        assertNotNull("Deque must not be null", deque);
        // After conversion the effective capacity should be 1.
        assertEquals("Effective capacity should be 1 when input capacity is 0",
                1, deque.remainingCapacity() + deque.size());

        // Verify that exactly one element can be stored.
        assertTrue("First offer must succeed", deque.offer(42));
        assertFalse("Second offer must fail because capacity is 1", deque.offer(43));
    }

    /**
     * Expert 3 – Edge case: negative capacity must also be converted to one.
     */
    @Test
    public void testCreatesDequeWithNegativeCapacityConvertsToOne() {
        QueueFactory factory = new QueueFactory();
        LinkedBlockingDeque<Object> deque = factory.newLinkedBlockingDeque(-5);

        assertNotNull("Deque must not be null", deque);
        assertEquals("Effective capacity should be 1 when input capacity is negative",
                1, deque.remainingCapacity() + deque.size());

        // Verify capacity enforcement.
        assertTrue("First offer must succeed", deque.offer(new Object()));
        assertFalse("Second offer must fail because capacity is 1", deque.offer(new Object()));
    }

    /**
     * Expert 1 – Additional verification: the deque respects FIFO order for offers/polls.
     */
    @Test
    public void testDequeMaintainsInsertionOrder() {
        QueueFactory factory = new QueueFactory();
        LinkedBlockingDeque<String> deque = factory.newLinkedBlockingDeque(3);

        deque.offer("first");
        deque.offer("second");
        deque.offer("third");

        assertEquals("first", deque.pollFirst());
        assertEquals("second", deque.pollFirst());
        assertEquals("third", deque.pollFirst());
        assertNull("Deque should be empty after polling all elements", deque.pollFirst());
    }

    /**
     * Expert 2 – Stress test: very large capacity (Integer.MAX_VALUE) should be accepted
     * without throwing an exception. We only verify that the object is created;
     * we do not attempt to fill it because that would be impractical.
     */
    @Test
    public void testCreatesDequeWithMaxIntCapacity() {
        QueueFactory factory = new QueueFactory();
        LinkedBlockingDeque<String> deque = factory.newLinkedBlockingDeque(Integer.MAX_VALUE);

        assertNotNull("Deque must be created even with Integer.MAX_VALUE capacity", deque);
        // The remaining capacity should be Integer.MAX_VALUE because the deque is empty.
        assertEquals("Remaining capacity should equal the requested max capacity",
                Integer.MAX_VALUE, deque.remainingCapacity());
    }

    /**
     * Expert 3 – Generic type inference: the method should work for any reference type.
     */
    @Test
    public void testGenericTypeInference() {
        QueueFactory factory = new QueueFactory();

        // Using String as the generic type.
        LinkedBlockingDeque<String> stringDeque = factory.newLinkedBlockingDeque(2);
        assertTrue(stringDeque.offer("hello"));
        assertEquals("hello", stringDeque.poll());

        // Using a custom type.
        class Custom {}
        LinkedBlockingDeque<Custom> customDeque = factory.newLinkedBlockingDeque(2);
        Custom instance = new Custom();
        assertTrue(customDeque.offer(instance));
        assertSame("Deque should return the same Custom instance that was offered", instance, customDeque.poll());
    }
}
