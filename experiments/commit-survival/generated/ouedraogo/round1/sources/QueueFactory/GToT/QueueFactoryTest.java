package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.LinkedBlockingDeque;

/**
 * Comprehensive JUnit‑4 test suite for {@link QueueFactory}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>basic successful creation of a {@link LinkedBlockingDeque}</li>
 *   <li>capacity handling for normal, zero and negative values</li>
 *   <li>behaviour when the queue reaches its declared capacity</li>
 *   <li>type‑safety of the generic factory method</li>
 * </ul>
 */
public class QueueFactoryTest {

    private final QueueFactory factory = new QueueFactory();

    /**
     * Verify that a positive capacity is honoured.
     */
    @Test
    public void testNewLinkedBlockingDeque_PositiveCapacity() {
        int capacity = 5;
        LinkedBlockingDeque<String> deque = factory.<String>newLinkedBlockingDeque(capacity);

        assertNotNull("Factory must not return null", deque);
        // size is initially 0
        assertEquals("New deque should be empty", 0, deque.size());
        // remaining capacity should equal the requested capacity
        assertEquals("Remaining capacity should match the requested value",
                     capacity, deque.remainingCapacity());
    }

    /**
     * Verify that a capacity of zero is converted to one.
     */
    @Test
    public void testNewLinkedBlockingDeque_ZeroCapacityConvertedToOne() {
        LinkedBlockingDeque<Integer> deque = factory.<Integer>newLinkedBlockingDeque(0);

        assertNotNull(deque);
        // The effective capacity must be 1
        assertEquals("Zero capacity must be promoted to 1", 1, deque.remainingCapacity());

        // Adding one element should succeed
        assertTrue("First offer should succeed", deque.offer(42));
        // Now the queue is full – second offer must fail
        assertFalse("Second offer must fail when capacity is 1", deque.offer(43));
    }

    /**
     * Verify that a negative capacity is also converted to one.
     */
    @Test
    public void testNewLinkedBlockingDeque_NegativeCapacityConvertedToOne() {
        LinkedBlockingDeque<String> deque = factory.<String>newLinkedBlockingDeque(-10);

        assertNotNull(deque);
        assertEquals("Negative capacity must be promoted to 1", 1, deque.remainingCapacity());

        // First element fits
        assertTrue(deque.offer("first"));
        // Second element must be rejected
        assertFalse(deque.offer("second"));
    }

    /**
     * Verify that the queue enforces its bound: once the declared capacity
     * is reached, further non‑blocking insertions return {@code false}.
     */
    @Test
    public void testNewLinkedBlockingDeque_BoundEnforcement() {
        int capacity = 3;
        LinkedBlockingDeque<String> deque = factory.<String>newLinkedBlockingDeque(capacity);

        // Fill the queue up to its capacity
        assertTrue(deque.offer("a"));
        assertTrue(deque.offer("b"));
        assertTrue(deque.offer("c"));
        assertEquals("Queue should be full", 0, deque.remainingCapacity());

        // Additional offer must fail (non‑blocking)
        assertFalse("Offer beyond capacity must return false", deque.offer("d"));
    }

    /**
     * Verify that the generic type is preserved – the returned deque
     * should accept only the declared element type at compile time.
     * (The test compiles only if the generic signature is correct.)
     */
    @Test
    public void testNewLinkedBlockingDeque_GenericTypeSafety() {
        LinkedBlockingDeque<Long> deque = factory.<Long>newLinkedBlockingDeque(2);

        // These lines compile only if the generic type is correctly propagated
        assertTrue(deque.offer(100L));
        assertTrue(deque.offer(200L));

        // Uncommenting the following line would cause a compile‑time error,
        // proving that the deque is not a raw type:
        // deque.offer("not a Long");
    }

    /**
     * Verify that an extremely large capacity (close to {@link Integer#MAX_VALUE})
     * does not cause unexpected behaviour during construction.
     * We do not actually fill the queue – we only check that construction succeeds
     * and that the reported remaining capacity matches the requested value.
     */
    @Test
    public void testNewLinkedBlockingDeque_LargeCapacity() {
        int largeCapacity = Integer.MAX_VALUE - 8; // a safe large value for the JVM
        LinkedBlockingDeque<Object> deque = factory.<Object>newLinkedBlockingDeque(largeCapacity);

        assertNotNull(deque);
        assertEquals("Remaining capacity should equal the large requested value",
                     largeCapacity, deque.remainingCapacity());
    }
}
