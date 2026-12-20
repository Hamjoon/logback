package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.LinkedBlockingDeque;

public class QueueFactory_newLinkedBlockingDeque_1_SBTest {

    @Test
    public void testNewLinkedBlockingDeque() {
        // Create an instance of QueueFactory because newLinkedBlockingDeque is not static
        QueueFactory factory = new QueueFactory();

        // Case 1: capacity less than 1 should be treated as 1
        LinkedBlockingDeque<String> deque1 = factory.newLinkedBlockingDeque(0);
        assertEquals(0, deque1.size());

        // first element should be accepted
        deque1.add("first");
        assertEquals(1, deque1.size());

        // second element must fail with IllegalStateException (capacity is 1)
        try {
            deque1.add("second");
            fail("Expected IllegalStateException when adding beyond capacity of 1");
        } catch (IllegalStateException e) {
            // expected
        }

        // Case 2: positive capacity should be honoured
        int capacity = 3;
        LinkedBlockingDeque<Integer> deque2 = factory.newLinkedBlockingDeque(capacity);
        assertEquals(0, deque2.size());

        // fill up to the declared capacity
        for (int i = 0; i < capacity; i++) {
            deque2.add(i);
        }
        assertEquals(capacity, deque2.size());

        // adding one more element must fail with IllegalStateException
        try {
            deque2.add(99);
            fail("Expected IllegalStateException when adding beyond declared capacity");
        } catch (IllegalStateException e) {
            // expected
        }
    }
}
