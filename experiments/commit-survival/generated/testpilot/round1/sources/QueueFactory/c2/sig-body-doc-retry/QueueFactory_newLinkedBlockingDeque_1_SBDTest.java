package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.LinkedBlockingDeque;

public class QueueFactory_newLinkedBlockingDeque_1_SBDTest {

    @Test
    public void testNewLinkedBlockingDeque() {
        // Create an instance of QueueFactory because the method is non‑static
        QueueFactory factory = new QueueFactory();

        // Test that a non‑positive capacity is coerced to 1
        LinkedBlockingDeque<String> queueWithZero = factory.newLinkedBlockingDeque(0);
        assertNotNull("Queue should not be null", queueWithZero);
        assertTrue("Queue should be a LinkedBlockingDeque", queueWithZero instanceof LinkedBlockingDeque);
        // Fill the queue up to its effective capacity (1) – should succeed
        assertTrue("First offer must succeed (capacity 1)", queueWithZero.offer("first"));
        // Second offer must fail because the queue is full
        assertFalse("Second offer must fail (queue full)", queueWithZero.offer("second"));

        // Test that a positive capacity is honoured
        int requestedCapacity = 3;
        LinkedBlockingDeque<Integer> queueWithThree = factory.newLinkedBlockingDeque(requestedCapacity);
        assertNotNull("Queue should not be null", queueWithThree);
        // Fill up to the requested capacity – all offers should succeed
        for (int i = 0; i < requestedCapacity; i++) {
            assertTrue("Offer " + i + " must succeed (capacity " + requestedCapacity + ")", queueWithThree.offer(i));
        }
        // One more offer should fail because the queue is now full
        assertFalse("Offer beyond capacity must fail (queue full)", queueWithThree.offer(99));
    }
}
