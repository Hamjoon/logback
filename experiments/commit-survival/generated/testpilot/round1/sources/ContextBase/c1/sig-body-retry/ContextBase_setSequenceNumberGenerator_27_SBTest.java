package ch.qos.logback.core;

import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ContextBase_setSequenceNumberGenerator_27_SBTest {

    /**
     * Simple {@link SequenceNumberGenerator} implementation that returns a fixed value
     * and records whether its {@code getNextSequenceNumber()} method was invoked.
     */
    private static class FixedSequenceNumberGenerator implements SequenceNumberGenerator {
        private final long value;
        private boolean invoked = false;

        FixedSequenceNumberGenerator(long value) {
            this.value = value;
        }

        @Override
        public long getNextSequenceNumber() {
            invoked = true;
            return value;
        }

        boolean wasInvoked() {
            return invoked;
        }
    }

    @Test
    public void testSetSequenceNumberGenerator() throws Exception {
        // Arrange: create a ContextBase instance and a deterministic generator
        ContextBase context = new ContextBase();
        FixedSequenceNumberGenerator generator = new FixedSequenceNumberGenerator(42L);

        // Act: inject the generator into the context
        context.setSequenceNumberGenerator(generator);

        // Use reflection to call the (potentially version‑specific) method
        Method nextSeqMethod = ContextBase.class.getMethod("getNextSequenceNumber");
        long result = (Long) nextSeqMethod.invoke(context);

        // Assert: the context should delegate to the injected generator
        assertEquals("ContextBase should delegate to the injected SequenceNumberGenerator",
                42L, result);
        assertTrue("The generator's getNextSequenceNumber() should have been invoked",
                generator.wasInvoked());
    }
}
