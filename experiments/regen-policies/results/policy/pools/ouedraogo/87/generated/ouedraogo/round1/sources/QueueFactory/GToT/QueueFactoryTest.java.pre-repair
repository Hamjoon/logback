package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.LinkedBlockingDeque;

/**
 * Comprehensive JUnit‑4 test suite for {@link QueueFactory}.
 *
 * The tests cover:
 * <ul>
 *   <li>basic creation of a {@link LinkedBlockingDeque}</li>
 *   <li>automatic correction of illegal capacities (≤ 0)</li>
 *   <li>verification that the queue respects the requested capacity</li>
 *   <li>type‑safety of the generic factory method</li>
 *   <li>behaviour of the queue when it becomes full (offer returns {@code false})</li>
 * </ul>
 */
public class QueueFactoryTest {

    /**
     * Helper that creates a factory instance.
     */
    private QueueFactory factory() {
        return new QueueFactory();
    }

    /* --------------------------------------------------------------------- */
    /*  BASIC FUNCTIONALITY                                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void shouldCreateLinkedBlockingDequeWithPositiveCapacity() {
        int capacity = 3;
        LinkedBlockingDeque<Integer> queue = factory().newLinkedBlockingDeque(capacity);
        assertNotNull("Factory must not return null", queue);
        // remainingCapacity() returns the number of additional elements that can be added
        assertThat("Remaining capacity must equal the requested capacity",
                queue.remainingCapacity(), is(capacity));
    }

    /* --------------------------------------------------------------------- */
    /*  EDGE CASES – ZERO OR NEGATIVE CAPACITY                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void shouldConvertZeroCapacityToOne() {
        LinkedBlockingDeque<Object> queue = factory().newLinkedBlockingDeque(0);
        assertNotNull(queue);
        assertThat(queue.remainingCapacity(), is(1));
    }

    @Test
    public void shouldConvertNegativeCapacityToOne() {
        LinkedBlockingDeque<Object> queue = factory().newLinkedBlockingDeque(-42);
        assertNotNull(queue);
        assertThat(queue.remainingCapacity(), is(1));
    }

    /* --------------------------------------------------------------------- */
    /*  CAPACITY ENFORCEMENT – QUEUE BECOMES FULL                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void shouldRejectElementsWhenQueueIsFull() {
        int capacity = 2;
        LinkedBlockingDeque<String> queue = factory().newLinkedBlockingDeque(capacity);
        assertTrue(queue.offer("first"));
        assertTrue(queue.offer("second"));
        // Queue is now full; further offers must return false (non‑blocking)
        assertFalse("Queue should refuse additional elements when full",
                queue.offer("third"));
        // remainingCapacity must be zero
        assertThat(queue.remainingCapacity(), is(0));
    }

    /* --------------------------------------------------------------------- */
    /*  GENERIC TYPE SAFETY                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void shouldPreserveGenericTypeInformation() {
        LinkedBlockingDeque<String> stringQueue = factory().newLinkedBlockingDeque(5);
        assertTrue(stringQueue.offer("hello"));
        assertTrue(stringQueue.offer("world"));
        assertThat(stringQueue.peek(), equalTo("hello"));
        assertThat(stringQueue.pollLast(), equalTo("world"));
    }

    /* --------------------------------------------------------------------- */
    /*  ADDITIONAL VERIFICATION – INSTANCE TYPE                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void shouldReturnInstanceOfLinkedBlockingDeque() {
        LinkedBlockingDeque<Integer> queue = factory().newLinkedBlockingDeque(1);
        assertTrue("Returned object must be a LinkedBlockingDeque",
                queue instanceof LinkedBlockingDeque);
    }
}
