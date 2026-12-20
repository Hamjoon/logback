package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Tests the {@link DefaultInvocationGate#getInvocationCounter()} method.
 *
 * The original test used methods that are not present in the current
 * {@code DefaultInvocationGate} implementation (e.g. {@code open()},
 * {@code close()}, {@code tryEnter()}, etc.).  This version verifies the
 * counter behaviour by accessing the internal {@code AtomicLong} that backs
 * the counter via reflection.  This keeps the test compile‑time safe while
 * still exercising the observable contract of {@code getInvocationCounter()}.
 */
public class DefaultInvocationGate_getInvocationCounter_3_STest {

    @Test
    public void testGetInvocationCounter() throws Exception {
        // Create a new gate instance
        DefaultInvocationGate gate = new DefaultInvocationGate();

        // Initially the counter should be zero
        assertEquals(0L, gate.getInvocationCounter());

        // -----------------------------------------------------------------
        // The current implementation does not expose a public API to
        // increment the counter (e.g. tryEnter()).  We therefore obtain a
        // reference to the private AtomicLong that stores the counter and
        // manipulate it directly via reflection.
        // -----------------------------------------------------------------
        Field counterField = DefaultInvocationGate.class.getDeclaredField("invocationCounter");
        counterField.setAccessible(true);
        AtomicLong internalCounter = (AtomicLong) counterField.get(gate);

        // Simulate two successful entries
        internalCounter.incrementAndGet();
        assertEquals(1L, gate.getInvocationCounter());

        internalCounter.incrementAndGet();
        assertEquals(2L, gate.getInvocationCounter());

        // No further increments – the value must stay the same
        assertEquals(2L, gate.getInvocationCounter());
    }
}
