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
 *   <li>Typical usage with a positive capacity.</li>
 *   <li>Edge cases where the supplied capacity is zero or negative (should be coerced to 1).</li>
 *   <li>Behaviour of the returned {@link LinkedBlockingDeque} with respect to its bounded capacity.</li>
 *   <li>Ensuring each call returns a distinct queue instance.</li>
 * </ul>
 */
public class QueueFactoryTest {

    private final QueueFactory factory = new QueueFactory();

    /**
     * Verify that a positive capacity is honoured and that the queue behaves as a bounded
     * {@link LinkedBlockingDeque}. The test adds exactly {@code capacity} elements and checks
     * that the size matches, then attempts to add one more element using {@code add},
     * which should throw {@link IllegalStateException}.
     */
    @Test
    public void testTypicalPositiveCapacity() {
        int capacity = 5;
        LinkedBlockingDeque<String> queue = factory.newLinkedBlockingDeque(capacity);
        assertNotNull(queue);
        assertThat(queue, instanceOf(LinkedBlockingDeque.class));

        // Fill the queue to its declared capacity.
        for (int i = 0; i < capacity; i++) {
            assertTrue(queue.offer("elem-" + i));
        }
        assertEquals(capacity, queue.size());

        // Adding another element with add() must fail because the queue is full.
        try {
            queue.add("overflow");
            fail("Expected IllegalStateException when adding beyond capacity");
        } catch (IllegalStateException expected) {
            // expected exception
        }
    }

    /**
     * Verify that capacities less than 1 are automatically converted to 1.
     * The test runs the factory method with 0 and -10 and checks that the resulting queue
     * only accepts a single element.
     */
    @Test
    public void testZeroOrNegativeCapacityIsCoercedToOne() {
        int[] badCapacities = {0, -10};

        for (int badCap : badCapacities) {
            LinkedBlockingDeque<Integer> queue = factory.newLinkedBlockingDeque(badCap);
            assertNotNull(queue);

            // The queue should accept exactly one element.
            assertTrue(queue.offer(42));
            assertEquals(1, queue.size());

            // Adding a second element must fail.
            try {
                queue.add(99);
                fail("Expected IllegalStateException for capacity 1 when adding second element (original capacity: " + badCap + ")");
            } catch (IllegalStateException expected) {
                // expected
            }
        }
    }

    /**
     * Ensure that each invocation of {@code newLinkedBlockingDeque} returns a fresh
     * independent instance. Mutating one queue must not affect another.
     */
    @Test
    public void testFactoryReturnsDistinctInstances() {
        LinkedBlockingDeque<String> q1 = factory.newLinkedBlockingDeque(3);
        LinkedBlockingDeque<String> q2 = factory.newLinkedBlockingDeque(3);

        assertNotSame("Factory should return distinct queue instances", q1, q2);

        q1.offer("first");
        assertEquals(1, q1.size());
        assertEquals(0, q2.size());

        q2.offer("second");
        assertEquals(1, q2.size());
        assertEquals(1, q1.size());

        // Verify contents are independent.
        assertEquals("first", q1.peek());
        assertEquals("second", q2.peek());
    }

    /**
     * Additional sanity check: a relatively large capacity should behave the same way.
     * This guards against accidental overflow handling inside the factory.
     */
    @Test
    public void testLargeCapacity() {
        int largeCapacity = 10_000;
        LinkedBlockingDeque<Integer> queue = factory.newLinkedBlockingDeque(largeCapacity);
        assertNotNull(queue);
        assertEquals(0, queue.size());

        // Add a few elements and ensure they are accepted.
        for (int i = 0; i < 100; i++) {
            assertTrue(queue.offer(i));
        }
        assertEquals(100, queue.size());
    }
}
