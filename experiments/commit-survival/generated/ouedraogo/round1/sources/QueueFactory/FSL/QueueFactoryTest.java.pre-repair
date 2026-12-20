package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.LinkedBlockingDeque;

/**
 * Unit tests for {@link QueueFactory}.
 *
 * The tests cover:
 * <ul>
 *   <li>Correct handling of positive, zero and negative capacities.</li>
 *   <li>Returned queue is a {@link LinkedBlockingDeque} with the expected bound.</li>
 *   <li>Behavior of the bounded deque (accepts up to its capacity and then rejects further inserts).</li>
 *   <li>Generic type preservation.</li>
 * </ul>
 */
public class QueueFactoryTest {

    private final QueueFactory factory = new QueueFactory();

    @Test
    public void newLinkedBlockingDeque_positiveCapacity_behavesAsBoundedDeque() throws Exception {
        int capacity = 5;
        LinkedBlockingDeque<Integer> deque = factory.<Integer>newLinkedBlockingDeque(capacity);

        // basic sanity checks
        assertNotNull("Factory must not return null", deque);
        assertThat("Returned instance must be a LinkedBlockingDeque", deque, instanceOf(LinkedBlockingDeque.class));
        assertEquals("Deque should be empty initially", 0, deque.size());

        // fill the deque up to its capacity
        for (int i = 0; i < capacity; i++) {
            boolean offered = deque.offer(i);
            assertTrue("Offer should succeed while below capacity (i=" + i + ")", offered);
        }
        assertEquals("Deque size must equal the configured capacity", capacity, deque.size());

        // further offers must fail (non‑blocking offer returns false)
        assertFalse("Offer must fail when deque is full", deque.offer(99));

        // verify FIFO order
        for (int i = 0; i < capacity; i++) {
            Integer polled = deque.poll();
            assertEquals("Elements must be retrieved in FIFO order", Integer.valueOf(i), polled);
        }
        assertTrue("Deque must be empty after removing all elements", deque.isEmpty());
    }

    @Test
    public void newLinkedBlockingDeque_zeroCapacity_isConvertedToOne() throws Exception {
        LinkedBlockingDeque<String> deque = factory.<String>newLinkedBlockingDeque(0);

        assertNotNull(deque);
        assertEquals("Zero capacity must be upgraded to 1", 0, deque.size());

        // first element should be accepted
        assertTrue("First offer should succeed (capacity = 1)", deque.offer("first"));
        // second element must be rejected
        assertFalse("Second offer must fail because effective capacity is 1", deque.offer("second"));

        // clean up
        assertEquals("Polled element must be the first one offered", "first", deque.poll());
        assertTrue("Deque must be empty after poll", deque.isEmpty());
    }

    @Test
    public void newLinkedBlockingDeque_negativeCapacity_isConvertedToOne() throws Exception {
        LinkedBlockingDeque<Double> deque = factory.<Double>newLinkedBlockingDeque(-10);

        assertNotNull(deque);
        // capacity is internally 1, so we can add exactly one element
        assertTrue("Offer should succeed for the first element", deque.offer(3.14));
        assertFalse("Second offer must fail because effective capacity is 1", deque.offer(2.71));

        // verify the stored value
        assertEquals(Double.valueOf(3.14), deque.poll());
        assertTrue("Deque should be empty after poll", deque.isEmpty());
    }

    @Test
    public void newLinkedBlockingDeque_genericType_isPreserved() throws Exception {
        // Create a deque for a custom type (here we just use String for simplicity)
        LinkedBlockingDeque<String> stringDeque = factory.<String>newLinkedBlockingDeque(2);
        assertTrue(stringDeque.offer("hello"));
        assertTrue(stringDeque.offer("world"));

        // The returned elements must be of the declared generic type
        String first = stringDeque.poll();
        String second = stringDeque.poll();

        assertThat(first, is(instanceOf(String.class)));
        assertThat(second, is(instanceOf(String.class)));
        assertEquals("hello", first);
        assertEquals("world", second);
    }

    @Test(expected = NullPointerException.class)
    public void newLinkedBlockingDeque_offerNull_throwsNullPointerException() {
        LinkedBlockingDeque<Object> deque = factory.<Object>newLinkedBlockingDeque(3);
        // LinkedBlockingDeque does not allow null elements; the contract is to throw NPE
        deque.offer(null);
    }
}
