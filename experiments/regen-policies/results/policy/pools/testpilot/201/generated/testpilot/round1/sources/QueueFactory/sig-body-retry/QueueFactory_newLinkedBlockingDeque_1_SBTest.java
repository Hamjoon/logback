package ch.qos.logback.core.net;

import ch.qos.logback.core.net.QueueFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.LinkedBlockingDeque;

public class QueueFactory_newLinkedBlockingDeque_1_SBTest {

    @Test
    public void testNewLinkedBlockingDeque() {
        // Create an instance of QueueFactory because newLinkedBlockingDeque is non‑static
        QueueFactory factory = new QueueFactory();

        // Test that a non‑positive capacity is treated as 1
        LinkedBlockingDeque<String> dequeOne = factory.newLinkedBlockingDeque(0);
        assertNotNull("Deque should not be null", dequeOne);
        // Should be able to add exactly one element
        dequeOne.add("first");
        // Adding a second element must fail with IllegalStateException
        try {
            dequeOne.add("second");
            fail("Expected IllegalStateException when adding beyond capacity 1");
        } catch (IllegalStateException expected) {
            // expected
        }

        // Test a normal positive capacity
        int capacity = 3;
        LinkedBlockingDeque<Integer> dequeThree = factory.newLinkedBlockingDeque(capacity);
        assertNotNull("Deque should not be null", dequeThree);
        // Fill up to the declared capacity
        for (int i = 0; i < capacity; i++) {
            dequeThree.add(i);
        }
        // Adding one more element must fail with IllegalStateException
        try {
            dequeThree.add(99);
            fail("Expected IllegalStateException when adding beyond capacity " + capacity);
        } catch (IllegalStateException expected) {
            // expected
        }

        // Verify that a negative capacity is also treated as 1
        LinkedBlockingDeque<Double> dequeNeg = factory.newLinkedBlockingDeque(-5);
        assertNotNull("Deque should not be null", dequeNeg);
        dequeNeg.add(1.0);
        try {
            dequeNeg.add(2.0);
            fail("Expected IllegalStateException when adding beyond capacity 1 for negative input");
        } catch (IllegalStateException expected) {
            // expected
        }
    }
}
