package ch.qos.logback.core.net;

import ch.qos.logback.core.net.QueueFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.concurrent.LinkedBlockingDeque;

public class QueueFactory_newLinkedBlockingDeque_1_SBDTest {

    @Test
    public void testNewLinkedBlockingDeque() {
        QueueFactory factory = new QueueFactory();

        // Case 1: capacity less than 1 should be converted to 1
        LinkedBlockingDeque<String> dequeOne = factory.<String>newLinkedBlockingDeque(0);
        assertNotNull("Deque should not be null", dequeOne);
        // For a newly created empty deque, remainingCapacity equals the configured capacity
        assertThat("Capacity should be normalized to 1 when given 0", dequeOne.remainingCapacity(), Matchers.equalTo(1));
        // Verify that we can add exactly one element and then the deque reports no remaining capacity
        assertTrue("Should be able to add first element", dequeOne.offer("first"));
        assertThat("Remaining capacity should be 0 after adding one element", dequeOne.remainingCapacity(), Matchers.equalTo(0));
        assertFalse("Should not be able to add a second element (queue full)", dequeOne.offer("second"));

        // Case 2: capacity greater than 1 should be used as‑is
        int requestedCapacity = 5;
        LinkedBlockingDeque<Integer> dequeFive = factory.<Integer>newLinkedBlockingDeque(requestedCapacity);
        assertNotNull("Deque should not be null", dequeFive);
        assertThat("Capacity should match the requested value", dequeFive.remainingCapacity(), Matchers.equalTo(requestedCapacity));

        // Fill the deque to its capacity and verify behavior
        for (int i = 0; i < requestedCapacity; i++) {
            assertTrue("Should be able to add element " + i, dequeFive.offer(i));
        }
        assertThat("Remaining capacity should be 0 after filling", dequeFive.remainingCapacity(), Matchers.equalTo(0));
        assertFalse("Queue should reject additional elements when full", dequeFive.offer(999));
    }
}
