package ch.qos.logback.core.net;

import ch.qos.logback.core.net.QueueFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.LinkedBlockingDeque;

/**
 * Tests for {@link QueueFactory#newLinkedBlockingDeque(int)}.
 */
public class QueueFactory_newLinkedBlockingDeque_1_STest {

    @Test
    public void testNewLinkedBlockingDeque() {
        // Create a factory instance because the method is non‑static.
        QueueFactory factory = new QueueFactory();

        // 1. Normal capacity: deque should be empty initially and enforce the limit.
        LinkedBlockingDeque<String> deque = factory.newLinkedBlockingDeque(2);
        assertThat("Deque should be empty after creation", deque.isEmpty(), Matchers.is(true));
        assertThat("Deque size should be 0 after creation", deque.size(), Matchers.is(0));

        // Add two elements – should succeed.
        deque.addLast("first");
        deque.addLast("second");
        assertThat("Deque size after two adds", deque.size(), Matchers.is(2));

        // Adding a third element must fail with IllegalStateException (capacity reached).
        try {
            deque.addLast("third");
            fail("Expected IllegalStateException when adding beyond capacity");
        } catch (IllegalStateException e) {
            // expected
        }

        // 2. Zero capacity: any add should fail immediately.
        LinkedBlockingDeque<Integer> zeroCapDeque = factory.newLinkedBlockingDeque(0);
        assertThat("Zero‑capacity deque should be empty", zeroCapDeque.isEmpty(), Matchers.is(true));
        try {
            zeroCapDeque.addLast(1);
            fail("Expected IllegalStateException when adding to zero‑capacity deque");
        } catch (IllegalStateException e) {
            // expected
        }

        // 3. Negative capacity: constructor should reject it with IllegalArgumentException.
        try {
            factory.newLinkedBlockingDeque(-1);
            fail("Expected IllegalArgumentException for negative capacity");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
