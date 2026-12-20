package ch.qos.logback.core.net;

import ch.qos.logback.core.net.QueueFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.concurrent.LinkedBlockingDeque;

public class QueueFactory_newLinkedBlockingDeque_1_SDTest {

    @Test
    public void testNewLinkedBlockingDeque() {
        // Create a factory instance because newLinkedBlockingDeque is not static
        QueueFactory factory = new QueueFactory();

        // Test that a non‑positive capacity is coerced to 1
        LinkedBlockingDeque<String> dequeZero = factory.newLinkedBlockingDeque(0);
        assertNotNull("Deque should not be null", dequeZero);
        assertThat("Capacity should be coerced to 1", dequeZero.remainingCapacity(), Matchers.equalTo(1));
        assertTrue("Should be able to add one element", dequeZero.offer("first"));
        assertThat("Remaining capacity should be 0 after one element", dequeZero.remainingCapacity(), Matchers.equalTo(0));
        assertFalse("Should reject a second element when capacity is 1", dequeZero.offer("second"));

        // Test that a positive capacity is honoured
        int capacity = 5;
        LinkedBlockingDeque<Integer> dequePositive = factory.newLinkedBlockingDeque(capacity);
        assertNotNull("Deque should not be null", dequePositive);
        assertThat("Initial remaining capacity should match the requested capacity",
                dequePositive.remainingCapacity(), Matchers.equalTo(capacity));

        // Fill the deque to its capacity
        for (int i = 0; i < capacity; i++) {
            assertTrue("Should be able to add element " + i, dequePositive.offer(i));
        }
        assertThat("Remaining capacity should be 0 after filling", dequePositive.remainingCapacity(), Matchers.equalTo(0));
        assertFalse("Should reject additional element when full", dequePositive.offer(99));
    }
}
