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
        LinkedBlockingDeque<String> dequeMin = factory.<String>newLinkedBlockingDeque(0);
        assertNotNull("Deque should not be null when capacity is 0", dequeMin);
        // For a newly created empty deque, remainingCapacity equals the configured capacity
        assertThat("Capacity should be normalized to 1 when given 0", dequeMin.remainingCapacity(),
                Matchers.equalTo(1));

        // Case 2: capacity greater than 1 should be used as‑is
        int requestedCapacity = 5;
        LinkedBlockingDeque<Integer> deque = factory.<Integer>newLinkedBlockingDeque(requestedCapacity);
        assertNotNull("Deque should not be null when capacity is positive", deque);
        assertThat("Deque should have the requested capacity", deque.remainingCapacity(),
                Matchers.equalTo(requestedCapacity));
    }
}
