package ch.qos.logback.core.net;

import ch.qos.logback.core.net.QueueFactory;
import org.junit.Test;

import java.util.concurrent.LinkedBlockingDeque;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class QueueFactoryTest {

    private final QueueFactory factory = new QueueFactory();

    /**
     * Verify that a capacity of zero or a negative value is automatically
     * converted to a minimum capacity of one.
     */
    @Test
    public void testCapacityAdjustmentWhenZeroOrNegative() {
        // capacity = 0
        LinkedBlockingDeque<String> queueZero = factory.newLinkedBlockingDeque(0);
        assertThat(queueZero.remainingCapacity(), is(1));
        // capacity = -5
        LinkedBlockingDeque<Integer> queueNeg = factory.newLinkedBlockingDeque(-5);
        assertThat(queueNeg.remainingCapacity(), is(1));
    }

    /**
     * Verify that a positive capacity is honoured exactly.
     */
    @Test
    public void testCapacityPreservedWhenPositive() {
        int capacity = 7;
        LinkedBlockingDeque<String> queue = factory.newLinkedBlockingDeque(capacity);
        assertThat(queue.remainingCapacity(), is(capacity));
    }

    /**
     * Verify that the returned queue is bounded: adding more elements than the
     * declared capacity results in the expected failure behaviour.
     */
    @Test
    public void testQueueBoundedBehavior() {
        int capacity = 3;
        LinkedBlockingDeque<String> queue = factory.newLinkedBlockingDeque(capacity);

        // Fill the queue to its capacity using add (which should succeed)
        for (int i = 0; i < capacity; i++) {
            queue.add("elem-" + i);
        }
        assertThat(queue.remainingCapacity(), is(0));

        // Adding another element with add() must throw IllegalStateException
        try {
            queue.add("overflow");
            fail("Expected IllegalStateException when adding beyond capacity");
        } catch (IllegalStateException e) {
            // expected
        }

        // Adding another element with offer() must return false
        boolean offered = queue.offer("overflow");
        assertFalse("offer() should return false when the queue is full", offered);
    }

    /**
     * Verify that elements can be removed and that capacity is restored.
     */
    @Test
    public void testRemoveAndCapacityRestoration() {
        int capacity = 2;
        LinkedBlockingDeque<Integer> queue = factory.newLinkedBlockingDeque(capacity);

        queue.add(10);
        queue.add(20);
        assertThat(queue.remainingCapacity(), is(0));

        Integer first = queue.take(); // removes head
        assertEquals(Integer.valueOf(10), first);
        assertThat(queue.remainingCapacity(), is(1));

        queue.add(30); // should succeed now
        assertThat(queue.remainingCapacity(), is(0));
    }

    /**
     * Verify that each call to the factory returns a fresh, independent queue.
     */
    @Test
    public void testMultipleInstancesAreIndependent() {
        LinkedBlockingDeque<String> q1 = factory.newLinkedBlockingDeque(2);
        LinkedBlockingDeque<String> q2 = factory.newLinkedBlockingDeque(2);

        q1.add("a");
        q2.add("b");

        assertEquals("a", q1.peek());
        assertEquals("b", q2.peek());

        // Ensure that operations on one queue do not affect the other
        q1.take(); // removes "a"
        assertNull(q1.peek());
        assertEquals("b", q2.peek());
    }

    /**
     * Verify that the generic type parameter is preserved (compile‑time test).
     * The test merely compiles; runtime assertions are not required.
     */
    @Test
    public void testGenericTypePreservation() {
        LinkedBlockingDeque<CustomObject> queue = factory.newLinkedBlockingDeque(5);
        CustomObject obj = new CustomObject("test");
        queue.add(obj);
        assertSame(obj, queue.peek());
    }

    // Simple POJO used only for the generic‑type test above.
    private static class CustomObject {
        final String name;
        CustomObject(String name) { this.name = name; }
    }
}
