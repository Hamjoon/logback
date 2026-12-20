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

        // Act – create a deque with a positive capacity
        LinkedBlockingDeque<String> deque = factory.newLinkedBlockingDeque(3);

        // Assert – basic properties
        assertNotNull("Deque should not be null", deque);
        assertEquals("Deque should be empty initially", 0, deque.size());

        // Fill the deque up to its capacity
        assertTrue("First element should be accepted", deque.offer("first"));
        assertTrue("Second element should be accepted", deque.offer("second"));
        assertTrue("Third element should be accepted", deque.offer("third"));

        // Deque is now full – further offers must be rejected
        assertFalse("Fourth element should be rejected (capacity reached)", deque.offer("fourth"));

        // Verify size matches the capacity
        assertEquals("Deque size should equal its capacity", 3, deque.size());

        // Negative / zero capacity should throw IllegalArgumentException
        try {
            factory.newLinkedBlockingDeque(0);
            fail("Expected IllegalArgumentException for zero capacity");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        try {
            factory.newLinkedBlockingDeque(-5);
            fail("Expected IllegalArgumentException for negative capacity");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
