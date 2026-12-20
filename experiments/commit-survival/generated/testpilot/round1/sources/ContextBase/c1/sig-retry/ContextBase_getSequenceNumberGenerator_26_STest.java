package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ContextBase_getSequenceNumberGenerator_26_STest {

    /**
     * Helper that invokes the sequence‑number method on the supplied {@link SequenceNumberGenerator}
     * using reflection.  Different Logback versions expose the method under different names
     * (e.g. {@code getNextSequenceNumber()} or {@code nextSequenceNumber()}), so we try both.
     *
     * @param generator the generator instance
     * @return the next sequence number
     * @throws RuntimeException if neither method can be found or invoked
     */
    private static long invokeNextSequenceNumber(SequenceNumberGenerator generator) {
        try {
            // first try the modern name
            Method m = generator.getClass().getMethod("getNextSequenceNumber");
            return (Long) m.invoke(generator);
        } catch (NoSuchMethodException e) {
            // fall back to the older name
            try {
                Method m = generator.getClass().getMethod("nextSequenceNumber");
                return (Long) m.invoke(generator);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to invoke a sequence‑number method on " + generator, ex);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke getNextSequenceNumber on " + generator, e);
        }
    }

    @Test
    public void testGetSequenceNumberGenerator() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: obtain the SequenceNumberGenerator
        SequenceNumberGenerator generator = context.getSequenceNumberGenerator();

        // Assert: the generator must not be null
        assertNotNull("SequenceNumberGenerator should not be null", generator);

        // Assert: subsequent calls should return the same instance (singleton per context)
        SequenceNumberGenerator secondCall = context.getSequenceNumberGenerator();
        assertSame("Subsequent calls must return the same generator instance", generator, secondCall);

        // Act & Assert: verify that the generator produces a monotonically increasing sequence
        long first = invokeNextSequenceNumber(generator);
        long second = invokeNextSequenceNumber(generator);
        assertEquals("Second sequence number should be first + 1", first + 1, second);

        // Additional check: ensure that the sequence continues correctly after a few more calls
        long third = invokeNextSequenceNumber(generator);
        assertEquals("Third sequence number should be second + 1", second + 1, third);
    }
}
