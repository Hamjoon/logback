package ch.qos.logback.core.net;

import ch.qos.logback.core.net.QueueFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.concurrent.LinkedBlockingDeque;

public class QueueFactory_newLinkedBlockingDeque_1_SBTest {

    @Test
    public void testNewLinkedBlockingDeque() {
        QueueFactory factory = new QueueFactory();

        // Case 1: capacity less than 1 should be treated as 1
        LinkedBlockingDeque<String> dequeMin = factory.<String>newLinkedBlockingDeque(0);
        assertTrue("Deque should be empty initially", dequeMin.isEmpty());
        assertThat("Capacity should be normalized to 1 when given 0", dequeMin.remainingCapacity(),
                Matchers.is(1));

        // Case 2: positive capacity should be used as‑is
        int requestedCapacity = 5;
        LinkedBlockingDeque<Integer> dequePos = factory.<Integer>newLinkedBlockingDeque(requestedCapacity);
        assertTrue("Deque should be empty initially", dequePos.isEmpty());
        assertThat("Capacity should match the requested value", dequePos.remainingCapacity(),
                Matchers.is(requestedCapacity));
    }
}
