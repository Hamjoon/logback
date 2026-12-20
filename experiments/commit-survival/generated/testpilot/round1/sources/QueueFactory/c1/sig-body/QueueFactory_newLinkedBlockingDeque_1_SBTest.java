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

        // Case 1: capacity less than 1 should be coerced to 1
        LinkedBlockingDeque<Object> dequeZero = factory.newLinkedBlockingDeque(0);
        assertNotNull("Deque should not be null", dequeZero);
        // remainingCapacity() reflects the actual capacity of the deque
        assertEquals("Capacity less than 1 should be coerced to 1", 1, dequeZero.remainingCapacity());
        assertThat(dequeZero, Matchers.instanceOf(LinkedBlockingDeque.class));

        // Case 2: positive capacity should be used as‑is
        int expectedCapacity = 10;
        LinkedBlockingDeque<Object> dequePositive = factory.newLinkedBlockingDeque(expectedCapacity);
        assertNotNull("Deque should not be null", dequePositive);
        assertEquals("Deque should have the requested capacity", expectedCapacity, dequePositive.remainingCapacity());
        assertThat(dequePositive, Matchers.instanceOf(LinkedBlockingDeque.class));
    }
}
