package ch.qos.logback.core;

import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Verifies that {@link ContextBase#setSequenceNumberGenerator(SequenceNumberGenerator)}
 * correctly stores and returns the provided generator.
 *
 * The original test used Mockito to stub a method that does not exist in the
 * {@code SequenceNumberGenerator} interface of the version under test, which caused
 * compilation failures.  This fixed version supplies a simple concrete implementation
 * of the interface and checks that the same instance is returned after being set.
 */
public class ContextBase_setSequenceNumberGenerator_27_STest {

    /**
     * Simple {@link SequenceNumberGenerator} implementation used for testing.
     */
    private static class DummySequenceNumberGenerator implements SequenceNumberGenerator {
        private final long fixedValue;

        DummySequenceNumberGenerator(long fixedValue) {
            this.fixedValue = fixedValue;
        }

        @Override
        public long getNextSequenceNumber() {
            return fixedValue;
        }
    }

    @Test
    public void testSetSequenceNumberGenerator() {
        // Arrange: create a ContextBase instance and a dummy SequenceNumberGenerator
        ContextBase context = new ContextBase();
        DummySequenceNumberGenerator dummyGenerator = new DummySequenceNumberGenerator(42L);

        // Act: set the dummy generator on the context
        context.setSequenceNumberGenerator(dummyGenerator);

        // Assert: the generator retrieved from the context is the same instance that was set
        SequenceNumberGenerator retrieved = context.getSequenceNumberGenerator();
        assertSame("The retrieved generator should be the same instance that was set",
                dummyGenerator, retrieved);

        // Verify that the generator returns the expected sequence number
        long seq = retrieved.getNextSequenceNumber();
        assertEquals("The sequence number should be the value supplied by the dummy generator",
                42L, seq);
    }
}
