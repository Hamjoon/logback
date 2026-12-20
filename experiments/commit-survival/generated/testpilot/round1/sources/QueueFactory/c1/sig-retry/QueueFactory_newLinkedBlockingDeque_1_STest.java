package ch.qos.logback.core.net;

import ch.qos.logback.core.net.QueueFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.LinkedBlockingDeque;

public class QueueFactory_newLinkedBlockingDeque_1_STest {

    @Test
    public void testNewLinkedBlockingDeque() {
        // Arrange
        QueueFactory factory = new QueueFactory();

        // -------------------------------------------------
        // 1) Positive capacity – behaves as a bounded deque
        // -------------------------------------------------
        LinkedBlockingDeque<String> bounded = factory.newLinkedBlockingDeque(3);

        // basic properties
        assertNotNull("Deque should not be null", bounded);
        assertEquals("Deque should be empty initially", 0, bounded.size());

        // fill up to capacity
        assertTrue("First element should be accepted", bounded.offer("first"));
        assertTrue("Second element should be accepted", bounded.offer("second"));
        assertTrue("Third element should be accepted", bounded.offer("third"));

        // further offers must be rejected
        assertFalse("Fourth element should be rejected (capacity reached)", bounded.offer("fourth"));
        assertEquals("Deque size should equal its capacity", 3, bounded.size());

        // -------------------------------------------------
        // 2) Zero capacity – should behave as an unbounded deque
        // -------------------------------------------------
        LinkedBlockingDeque<String> unbounded = factory.newLinkedBlockingDeque(0);
        assertNotNull("Deque with zero capacity should not be null", unbounded);

        // offer more elements than the previous "capacity" and ensure they are all accepted
        for (int i = 0; i < 10; i++) {
            assertTrue("Element " + i + " should be accepted in unbounded deque", unbounded.offer("elem-" + i));
        }
        assertEquals("Unbounded deque should contain all offered elements", 10, unbounded.size());

        // -------------------------------------------------
        // 3) Negative capacity – must throw IllegalArgumentException
        // -------------------------------------------------
        try {
            factory.newLinkedBlockingDeque(-5);
            fail("Expected IllegalArgumentException for negative capacity");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
