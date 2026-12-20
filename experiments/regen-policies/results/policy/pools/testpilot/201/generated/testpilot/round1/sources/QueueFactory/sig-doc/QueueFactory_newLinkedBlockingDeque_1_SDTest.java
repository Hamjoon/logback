package ch.qos.logback.core.net;

import ch.qos.logback.core.net.QueueFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.LinkedBlockingDeque;

/**
 * Tests for {@link QueueFactory#newLinkedBlockingDeque(int)}.
 */
public class QueueFactory_newLinkedBlockingDeque_1_SDTest {

    @Test
    public void testNewLinkedBlockingDeque() {
        QueueFactory factory = new QueueFactory();

        // capacity <= 0 should be converted to 1
        LinkedBlockingDeque<Integer> dequeZero = factory.newLinkedBlockingDeque(0);
        assertNotNull("Deque should not be null for capacity 0", dequeZero);
        assertTrue("First offer must succeed (capacity 1)", dequeZero.offer(1));
        assertFalse("Second offer must fail (capacity should be 1)", dequeZero.offer(2));

        LinkedBlockingDeque<Integer> dequeNegative = factory.newLinkedBlockingDeque(-5);
        assertNotNull("Deque should not be null for negative capacity", dequeNegative);
        assertTrue("First offer must succeed (capacity 1)", dequeNegative.offer(10));
        assertFalse("Second offer must fail (capacity should be 1)", dequeNegative.offer(20));

        // positive capacity should be honoured
        int capacity = 3;
        LinkedBlockingDeque<String> dequePositive = factory.newLinkedBlockingDeque(capacity);
        assertNotNull("Deque should not be null for positive capacity", dequePositive);
        assertTrue(dequePositive.offer("a"));
        assertTrue(dequePositive.offer("b"));
        assertTrue(dequePositive.offer("c"));
        // The queue is now full; further offers must return false
        assertFalse("Offer beyond capacity must fail", dequePositive.offer("d"));
    }
}
