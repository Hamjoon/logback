package ch.qos.logback.core.net;

import ch.qos.logback.core.net.QueueFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.LinkedBlockingDeque;

public class QueueFactory_newLinkedBlockingDeque_1_SBDTest {

    @Test
    public void testNewLinkedBlockingDeque() {
        QueueFactory factory = new QueueFactory();

        // Normal positive capacity
        int positiveCapacity = 5;
        LinkedBlockingDeque<String> positiveQueue = factory.newLinkedBlockingDeque(positiveCapacity);
        assertNotNull("Queue should not be null for positive capacity", positiveQueue);
        // The queue is empty, so remainingCapacity() equals the configured capacity
        assertEquals("Remaining capacity should match the requested capacity",
                positiveCapacity, positiveQueue.remainingCapacity());

        // Zero capacity – should be converted to 1
        LinkedBlockingDeque<String> zeroQueue = factory.newLinkedBlockingDeque(0);
        assertNotNull("Queue should not be null for zero capacity", zeroQueue);
        assertEquals("Zero capacity should be converted to 1",
                1, zeroQueue.remainingCapacity());

        // Negative capacity – should also be converted to 1
        LinkedBlockingDeque<String> negativeQueue = factory.newLinkedBlockingDeque(-10);
        assertNotNull("Queue should not be null for negative capacity", negativeQueue);
        assertEquals("Negative capacity should be converted to 1",
                1, negativeQueue.remainingCapacity());
    }
}
