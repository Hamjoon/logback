package ch.qos.logback.core.net;

import ch.qos.logback.core.net.QueueFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.concurrent.LinkedBlockingDeque;

/**
 * Unit tests for {@link QueueFactory}.
 * <p>
 * The tests verify that the factory creates a {@link LinkedBlockingDeque}
 * with the correct effective capacity and that the resulting queue behaves
 * according to its contract (capacity limits, FIFO ordering, double‑ended
 * operations, and null‑element rejection).
 * </p>
 */
public class QueueFactoryTest {

    private final QueueFactory factory = new QueueFactory();

    /**
     * Verify that a capacity less than 1 is coerced to 1.
     */
    @Test
    public void createsDequeWithMinimumCapacity() {
        LinkedBlockingDeque<Integer> deque = factory.newLinkedBlockingDeque(0);

        // the remaining capacity of a fresh deque equals its configured capacity
        assertEquals("Capacity should be coerced to 1", 1, deque.remainingCapacity());

        // first element should be accepted
        assertTrue("First offer should succeed", deque.offer(10));

        // deque is now full, second offer must fail
        assertFalse("Second offer must fail because capacity is 1", deque.offer(20));

        // after a poll, we can offer again
        assertEquals(Integer.valueOf(10), deque.poll());
        assertTrue("Offer after poll should succeed", deque.offer(30));
        assertEquals(Integer.valueOf(30), deque.poll());
    }

    /**
     * Verify that a positive capacity is honoured exactly.
     */
    @Test
    public void createsDequeWithGivenPositiveCapacity() {
        int requested = 5;
        LinkedBlockingDeque<String> deque = factory.newLinkedBlockingDeque(requested);

        assertEquals("Remaining capacity should equal requested capacity",
                requested, deque.remainingCapacity());

        // Fill the deque to its capacity
        for (int i = 0; i < requested; i++) {
            assertTrue("Offer #" + i + " should succeed", deque.offer("elem-" + i));
        }

        // Queue is full – further offers must fail
        assertFalse("Offer beyond capacity must fail", deque.offer("extra"));

        // Remove one element and ensure we can add again
        assertEquals("elem-0", deque.poll());
        assertTrue("Offer after a poll should succeed", deque.offer("new"));
        assertEquals(requested, deque.size());
    }

    /**
     * Verify FIFO ordering for normal {@code offer}/{@code poll} operations
     * and LIFO ordering when using {@code offerFirst}/{@code pollFirst}.
     */
    @Test
    public void dequeBehavesAsExpectedForBothEnds() {
        LinkedBlockingDeque<Integer> deque = factory.newLinkedBlockingDeque(10);

        // Normal tail insertion (FIFO)
        deque.offer(1);
        deque.offer(2);
        deque.offer(3);
        assertEquals(Integer.valueOf(1), deque.poll()); // FIFO head removal
        assertEquals(Integer.valueOf(2), deque.poll());

        // Head insertion (LIFO)
        deque.offerFirst(100);
        deque.offerFirst(200);
        assertEquals(Integer.valueOf(200), deque.pollFirst()); // LIFO head removal
        assertEquals(Integer.valueOf(100), deque.pollFirst());

        // Tail insertion again
        deque.offerLast(400);
        assertEquals(Integer.valueOf(3), deque.pollLast()); // removing from tail
        assertEquals(Integer.valueOf(400), deque.pollLast()); // now empty
        assertTrue("Deque should be empty after removals", deque.isEmpty());
    }

    /**
     * Verify that the queue rejects {@code null} elements as per the JDK contract.
     */
    @Test(expected = NullPointerException.class)
    public void offeringNullThrowsNullPointerException() {
        LinkedBlockingDeque<Object> deque = factory.newLinkedBlockingDeque(2);
        deque.offer(null); // should throw NPE
    }

    /**
     * Verify that {@code poll} returns {@code null} when the deque is empty.
     */
    @Test
    public void pollOnEmptyDequeReturnsNull() {
        LinkedBlockingDeque<String> deque = factory.newLinkedBlockingDeque(3);
        assertNull("poll on empty deque must return null", deque.poll());
        assertNull("pollFirst on empty deque must return null", deque.pollFirst());
        assertNull("pollLast on empty deque must return null", deque.pollLast());
    }

    /**
     * Verify that the factory method is generic and preserves the element type.
     */
    @Test
    public void factoryPreservesGenericType() {
        LinkedBlockingDeque<String> stringDeque = factory.newLinkedBlockingDeque(2);
        assertTrue(stringDeque.offer("hello"));
        assertEquals("hello", stringDeque.poll());

        // The same factory call can produce a deque for a different type
        LinkedBlockingDeque<Integer> intDeque = factory.newLinkedBlockingDeque(2);
        assertTrue(intDeque.offer(42));
        assertEquals(Integer.valueOf(42), intDeque.poll());
    }
}
